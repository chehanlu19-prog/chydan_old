package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.MchRefundNotifyReqDto;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.account.dto.resp.BookBatchQueryRespDto;
import com.sunyard.woopay.service.account.dto.resp.BookQueryRespDto;
import com.sunyard.woopay.service.order.dto.order.RefundSplitDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.schedule.PaySplitSchedule;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description:支付分账
 * @Auther: li.xiang
 * @create: 2021/12/6
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExecuteRefundSplit {


	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private PaySplitSchedule paySplitSchedule;

	@Autowired
	private IntoFeign intoFeign;

	@Autowired
	private ExecutePaySplitDetail executePaySplitDetail;

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogAdjustService orderLogAdjustService;

	 /**
	 * 	退支付分账
	 * @return
	 */
	 @Transactional(rollbackFor = {Exception.class} )
	public RefundSplitDto refundPaySplit(OrderLogPay orderLogPay, OrderLogRefund orderLogRefund){
		//账户中心记账列表
		List<OrderLogSplit> freeBookSplitList = new ArrayList<>();
		//通道余额转账参数列表
		List<OrderLogSplit> gallerySplitList = new ArrayList<>();
		//账户中心记账列表
		List<OrderLogSplit> bookSplitList = new ArrayList<>();
		OrderLogSplit funderRefundSplit = null;
		 RefundSplitDto refundSplitDto = new RefundSplitDto();
		 //查询支付的账簿信息 冻结账簿+商户在途账簿
		 R mchResult = accountManage.queryElecBook(orderLogPay, OrderTypeEnum.REFUND.getCode());//退款
		 if (mchResult.isFail()) {
			 throw new OrderException("调账户中心查询账簿信息返回结果：{}",mchResult.getMsg());
		 }
		 List<BookBatchQueryRespDto.ElecBookRespDto> mElecBookList = (List<BookBatchQueryRespDto.ElecBookRespDto>) mchResult.getData();
		 BookBatchQueryRespDto.ElecBookRespDto freeAcctElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		 BookBatchQueryRespDto.ElecBookRespDto mchTheWayElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		 BookBatchQueryRespDto.ElecBookRespDto funderElecBook = null;
		 for (BookBatchQueryRespDto.ElecBookRespDto elecBook : mElecBookList) {
			 switch (AcctBookTypeEnum.get(elecBook.getBookType())) {
				 case FREE_BOOK: //商户冻结账户
					 freeAcctElecBook = elecBook;
					 break;
				 case PEND_BOOK://商户在途账簿
					 mchTheWayElecBook = elecBook;
					 break;
				 case FUNDER_BOOK://资方账簿
					 funderElecBook = elecBook;
					 break;
				 default:
			 }
		 }
		 //更新退款订单表分账状态为：分账中
		 updateRefundSplitStatus(orderLogRefund);
		 //商户冻结分账：商户在途账户-》商户冻结收款户
		 BigDecimal refundAmt = BigDecimal.ZERO;
		 if (funderElecBook == null && orderLogPay.getFunderPayAmt() !=null) {
			 refundAmt = orderLogPay.getOrderSumAmt().subtract(orderLogPay.getGalleryFeeAmt()).subtract(orderLogPay.getFunderPayAmt());
		 }else{
			 refundAmt = orderLogPay.getOrderSumAmt().subtract(orderLogPay.getGalleryFeeAmt());
		 }
		 OrderLogSplit mchRefund = executePaySplitDetail.splitCreate(SplitTypeEnum.REFUND_MCH.getCode(), refundAmt, orderLogRefund.getRefundId(), mchTheWayElecBook, freeAcctElecBook);
		 freeBookSplitList.add(mchRefund);
		 //若已分账则需等待资方分账 退垫资金额 商户在途账户-》资金方账户
		 if (funderElecBook != null ) {
			 OrderLogSplit fundSplit = executePaySplitDetail.splitCreate(SplitTypeEnum.REFUND_FUN.getCode(), orderLogPay.getFunderPayAmt(), orderLogRefund.getRefundId(), freeAcctElecBook, funderElecBook);
			 gallerySplitList.add(fundSplit);
			 bookSplitList.add(fundSplit);
			 funderRefundSplit = fundSplit;
		 }
		 createPayMktFeeSplit(orderLogRefund,freeAcctElecBook,gallerySplitList,bookSplitList);

		 boolean flag = accountManage.tradeAcctSplit(freeBookSplitList);
		 if(!flag){
			 throw new OrderException("调账户中心冻结退款金额失败！");
		 }
		 //批量更新分账信息表的记账状态： 已记账
		 orderLogSplitService.updateBatchSplitInfo(freeBookSplitList, SplitStatusEnum.ACCT_SUCCESS.getCode());

		 refundSplitDto.setBookSplitList(bookSplitList);
		 refundSplitDto.setGallerySplitList(gallerySplitList);
		 refundSplitDto.setFunderRefundSplit(funderRefundSplit);
		 return refundSplitDto;
		/* refundPaySplitCreate(gallerySplitList,bookSplitList,freeBookSplitList,funderRefundSplit,orderLogPay,orderLogRefund);
	*/

	 }

	/**
	 * 退款通道分账
	 * @param gallerySplitList
	 * @param bookSplitList
	 * @param funderRefundSplit
	 * @param orderLogPay
	 * @param orderLogRefund
	 */
	public void refundPayGallerySplit(List<OrderLogSplit> gallerySplitList,List<OrderLogSplit> bookSplitList,OrderLogSplit funderRefundSplit ,OrderLogPay orderLogPay, OrderLogRefund orderLogRefund){
		//调支付通道进行支付分账处理
		if(!paySplitSchedule.gallerySplit(gallerySplitList)){
			log.error("通道分账失败！");
			throw new OrderException("通道分账失败！");
		}
		//更新退款订单表的分账状态为：已分账
		orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), "", SplitStatusEnum.SPLIT_SUCCESS.getCode(),"","");
		if (bookSplitList.size()>0) {
			boolean splitFlag = accountManage.tradeAcctSplit(bookSplitList);
			if(!splitFlag){
				throw new OrderException("调账户中心退款分账记账失败！");
			}
			//批量更新分账信息表的记账状态： 已记账
			orderLogSplitService.updateBatchSplitInfo(bookSplitList, SplitStatusEnum.ACCT_SUCCESS.getCode());
		}
		//更新退款订单表的记账状态为：已记账
		orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), "", SplitStatusEnum.ACCT_SUCCESS.getCode(),"","");
		//若资方放款成功则需要通知信贷中心，商户退款成功
		if(funderRefundSplit !=null){
			//调信贷中心.商户退款通知接口
			MchRefundNotifyReqDto reqDto = mchRefundNotifyReqDto(orderLogPay.getOrderId(),funderRefundSplit);
			log.info("调信贷中心.商户退款通知接口入参：{}",reqDto);
			R result = intoFeign.mchRefundNotify(reqDto, SecurityConstants.FROM_IN);
			log.info("调信贷中心.商户退款通知接口出参：{}",result);
			if(!result.isSuccess()){
				log.error("调信贷中心.商户退款通知接失败:{}",result.getMsg());
				throw new OrderException("调信贷中心.商户退款通知接失败原因:"+result.getMsg());
			}
		}
	}
	/**
	 * 商户退款通知
	 * @return
	 */
	public MchRefundNotifyReqDto mchRefundNotifyReqDto(String orderId, OrderLogSplit orderLogSplit){
		MchRefundNotifyReqDto mchRefundNotifyReqDto = new MchRefundNotifyReqDto();
		mchRefundNotifyReqDto.setGalleryOrderId(orderLogSplit.getSplitId());
		mchRefundNotifyReqDto.setOrderId(orderId);
		mchRefundNotifyReqDto.setRefundAmt(orderLogSplit.getSplitAmt().toString());
		return mchRefundNotifyReqDto;
	}
	/**
	 * 营销支付退款分账
	 * @param orderLogRefund
	 * @param gallerySplitList
	 * @param bookSplitList
	 */
	public void createPayMktFeeSplit(OrderLogRefund orderLogRefund,BookBatchQueryRespDto.ElecBookRespDto pyerElecBook, List<OrderLogSplit> gallerySplitList, List<OrderLogSplit> bookSplitList){
		//根据订单号查询订单调整表
		List<OrderLogAdjust> list = orderLogAdjustService.getByOrderIdAndStatus(orderLogRefund.getRefundOriOrderId(),AdjustAcctStatusEnum.ADJUSTED.getCode());
		//List<OrderLogAdjust> list = orderLogAdjustService.list(wrapper);
		if(list == null){
			log.info("该支付订单号【{}】无对应的订单调整信息！",orderLogRefund.getRefundOriOrderId());
			return;
		}
		for (OrderLogAdjust orderLogAdjust: list){
			//查询原分账流水
			QueryWrapper splitWrapper = new QueryWrapper();
			splitWrapper.eq("order_id",orderLogAdjust.getOrderId());
			splitWrapper.eq("adjust_id",orderLogAdjust.getAdjustId());
			OrderLogSplit oriOrderLogSplit = orderLogSplitService.getOne(splitWrapper);
			OrderLogSplit mktSplit = new OrderLogSplit();
			mktSplit.setSplitId(sequence.nextNo());
			mktSplit.setOrderId(orderLogRefund.getRefundId());
			mktSplit.setAdjustId(orderLogAdjust.getAdjustId());
			mktSplit.setSplitAmt(orderLogAdjust.getAdjustAmt());
			mktSplit.setSplitType(SplitTypeEnum.REFUND_MARK.getCode());//营销放款
			mktSplit.setPyerSrcTp(pyerElecBook.getBlngSrcTp());
			mktSplit.setPyerId(pyerElecBook.getBlngSrcId());
			mktSplit.setPyerBookNo(pyerElecBook.getBookNo());
			mktSplit.setPyerAcctNo(pyerElecBook.getAcctNo());
			mktSplit.setPyerName(pyerElecBook.getAcctName());
			mktSplit.setPyerOutAcctNo(pyerElecBook.getOutUserId());
			mktSplit.setPyeeSrcTp(oriOrderLogSplit.getPyerSrcTp());
			mktSplit.setPyeeId(oriOrderLogSplit.getPyerId());
			mktSplit.setPyeeAcctNo(oriOrderLogSplit.getPyerAcctNo());
			mktSplit.setPyeeName(oriOrderLogSplit.getPyerName());
			mktSplit.setPyeeBookNo(oriOrderLogSplit.getPyerBookNo());
			mktSplit.setPyeeOutAcctNo(oriOrderLogSplit.getPyerOutAcctNo());
			if(mktSplit.getSplitAmt().compareTo(BigDecimal.ZERO)<=0){
				mktSplit.setSplitStatus(SplitStatusEnum.ACCT_SUCCESS.getCode());
			}else if(mktSplit.getPyeeSrcTp().equals(mktSplit.getPyerSrcTp())){
				mktSplit.setSplitStatus(SplitStatusEnum.SPLIT_SUCCESS.getCode());
				bookSplitList.add(mktSplit);
			}else{
				mktSplit.setSplitStatus(SplitStatusEnum.WAIT_SPLIT.getCode());
				gallerySplitList.add(mktSplit);
				bookSplitList.add(mktSplit);
			}
			log.info("登记分账信息表-营销分账实体参数：{}",mktSplit);
			if(!orderLogSplitService.saveInfo(mktSplit)){
				throw new OrderException("登记营销分账信息失败");
			}
		}
	}

	/**
	 * 更新退款订单分账状态
	 * @param orderLogRefund
	 */
	public void updateRefundSplitStatus(OrderLogRefund orderLogRefund){
		OrderLogRefund ordRefund = new OrderLogRefund();
		ordRefund.setSplitStatus(SplitStatusEnum.SPLITING.getCode());
		ordRefund.setUpdatedTime(LocalDateTime.now());
		ordRefund.setRefundId(orderLogRefund.getRefundId());
		if(!orderLogRefundService.updateById(ordRefund)){
			log.info("更新退款订单号：【{}】的分账状态为分账中时，更新失败",ordRefund.getRefundId());
			throw new OrderException("更新退款订单分账状态失败");
		}
	}

	/**
	 *退还款分账
	 * 1.退营销
	 * @param orderLogRefund
	 */
	@Transactional(rollbackFor = {Exception.class} )
	public RefundSplitDto refundRepaySplit(OrderLogPay orderLogPay, OrderLogRefund orderLogRefund){
		//通道余额转账参数列表
		List<OrderLogSplit> gallerySplitList = new ArrayList<>();
		//账户中心记账列表
		List<OrderLogSplit> bookSplitList = new ArrayList<>();
		RefundSplitDto refundSplitDto = new RefundSplitDto();
		createRepayMktFeeSplit(orderLogRefund,gallerySplitList,bookSplitList);
		//refundPayGallerySplit(gallerySplitList,bookSplitList,null,orderLogPay,orderLogRefund);
		//refundRepaySplitCreate(gallerySplitList,bookSplitList,orderLogPay,orderLogRefund);
		refundSplitDto.setGallerySplitList(gallerySplitList);
		refundSplitDto.setBookSplitList(bookSplitList);
		return refundSplitDto;
	}

	/**
	 * 退还款分账事务控制
	 * @param gallerySplitList
	 * @param bookSplitList
	 * @param orderLogPay
	 * @param orderLogRefund
	 */
	/*public void refundRepaySplit(List<OrderLogSplit> gallerySplitList,List<OrderLogSplit> bookSplitList,OrderLogPay orderLogPay, OrderLogRefund orderLogRefund){
		createRepayMktFeeSplit(orderLogRefund,gallerySplitList,bookSplitList);

	}*/

	/**
	 * 营销退款分账
	 * @param orderLogRefund
	 * @param gallerySplitList
	 * @param bookSplitList
	 */
	public void createRepayMktFeeSplit(OrderLogRefund orderLogRefund, List<OrderLogSplit> gallerySplitList, List<OrderLogSplit> bookSplitList){
		//根据订单号查询订单调整表
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("order_id",orderLogRefund.getRefundOriOrderId());
		List<OrderLogAdjust> list = orderLogAdjustService.list(wrapper);
		if(list == null){
			log.info("该订单号【{}】无对应的订单调整信息！",orderLogRefund.getRefundOriOrderId());
			return;
		}
		for (OrderLogAdjust orderLogAdjust: list){
			//查询原分账流水
			QueryWrapper splitWrapper = new QueryWrapper();
			splitWrapper.eq("order_id",orderLogAdjust.getOrderId());
			splitWrapper.eq("adjust_id",orderLogAdjust.getAdjustId());
			OrderLogSplit oriOrderLogSplit = orderLogSplitService.getOne(splitWrapper);
			//查询营销付款账户
			BookQueryRespDto pyerElecBook  = new BookQueryRespDto();
			if(RefundTypeEnum.REFUND.getCode().equals(orderLogRefund.getRefundType())){
				pyerElecBook.setBlngSrcId(oriOrderLogSplit.getPyeeId());
				pyerElecBook.setBlngSrcTp(oriOrderLogSplit.getPyeeSrcTp());
				pyerElecBook.setBookNo(oriOrderLogSplit.getPyeeBookNo());
				pyerElecBook.setAcctNo(oriOrderLogSplit.getPyeeAcctNo());
				pyerElecBook.setAcctName(oriOrderLogSplit.getPyeeName());
				pyerElecBook.setOutUserId(oriOrderLogSplit.getPyeeOutAcctNo());
			}
			OrderLogSplit mktSplit = new OrderLogSplit();
			mktSplit.setSplitId(sequence.nextNo());
			mktSplit.setOrderId(orderLogRefund.getRefundId());
			mktSplit.setAdjustId(orderLogAdjust.getAdjustId());
			mktSplit.setSplitAmt(orderLogAdjust.getAdjustAmt());
			mktSplit.setSplitType(SplitTypeEnum.REFUND_MARK.getCode());//营销放款
			mktSplit.setPyerSrcTp(pyerElecBook.getBlngSrcTp());
			mktSplit.setPyerId(pyerElecBook.getBlngSrcId());
			mktSplit.setPyerBookNo(pyerElecBook.getBookNo());
			mktSplit.setPyerAcctNo(pyerElecBook.getAcctNo());
			mktSplit.setPyerName(pyerElecBook.getAcctName());
			mktSplit.setPyerOutAcctNo(pyerElecBook.getOutUserId());
			mktSplit.setPyeeSrcTp(oriOrderLogSplit.getPyerSrcTp());
			mktSplit.setPyeeId(oriOrderLogSplit.getPyerId());
			mktSplit.setPyeeAcctNo(oriOrderLogSplit.getPyerAcctNo());
			mktSplit.setPyeeName(oriOrderLogSplit.getPyerName());
			mktSplit.setPyeeBookNo(oriOrderLogSplit.getPyerBookNo());
			mktSplit.setPyeeOutAcctNo(oriOrderLogSplit.getPyerOutAcctNo());
			if(mktSplit.getSplitAmt().compareTo(BigDecimal.ZERO)<=0){
				mktSplit.setSplitStatus(SplitStatusEnum.ACCT_SUCCESS.getCode());
			}else if(mktSplit.getPyeeSrcTp().equals(mktSplit.getPyerSrcTp())){
				mktSplit.setSplitStatus(SplitStatusEnum.SPLIT_SUCCESS.getCode());
				bookSplitList.add(mktSplit);
			}else{
				mktSplit.setSplitStatus(SplitStatusEnum.WAIT_SPLIT.getCode());
				gallerySplitList.add(mktSplit);
				bookSplitList.add(mktSplit);
			}
			log.info("登记分账信息表-营销分账实体参数：{}",mktSplit);
			if(!orderLogSplitService.saveInfo(mktSplit)){
				throw new OrderException("登记营销分账信息失败");
			}
		}
	}


}
