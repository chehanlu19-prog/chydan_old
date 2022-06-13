package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.BookQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.BookBatchQueryRespDto;
import com.sunyard.woopay.service.account.dto.resp.BookQueryRespDto;
import com.sunyard.woopay.service.order.exception.OrderException;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
	private AccountServiceFeign accountFeign;

	@Autowired
	private ExecutePaySplitDetail executePaySplitDetail;

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogAdjustService orderLogAdjustService;
	/**
	 * 	退款分账 总流程
	 * 	退款备付金->商户收款账户
	 * 	退款备付金->资方收款账户
	 * @return
	 */
	@Transactional(rollbackFor = {Exception.class} )
	public Map refundSplitDetail(OrderLogPay orderLogPay, OrderLogRefund orderLogRefund){
		log.info("退款分账明细开始");
		//通道余额转账参数列表
		List<OrderLogSplit> galleryList = new ArrayList<>();
		//账户中心记账列表
		List<OrderLogSplit> bookList = new ArrayList<>();
		List<OrderLogSplit> splitList = new ArrayList<>();
		Map splitMap = new HashMap();

		//更新退款订单表分账状态为：分账中
		OrderLogRefund ordRefund = new OrderLogRefund();
		ordRefund.setSplitStatus(SplitStatusEnum.SPLITING.getCode());
		ordRefund.setUpdatedTime(LocalDateTime.now());
		ordRefund.setRefundId(orderLogRefund.getRefundId());
		if(!orderLogRefundService.updateById(ordRefund)){
			log.info("更新退款订单号：【{}】的分账状态为分账中时，更新失败",ordRefund.getRefundId());
			throw new OrderException("更新退款订单分账状态失败");
		}
		OrderLogSplit funderRefundSplit = null;
		if(RefundTypeEnum.PAY.getCode().equals(orderLogRefund.getRefundType())){
			splitList = refundPaySplit(orderLogPay,orderLogRefund);
		}

		log.info("营销分账-支持退支付和退还款营销");
		List<OrderLogSplit> mktList = createMktFeeSplit(orderLogRefund);
		splitList.addAll(mktList);
		//遍历分账流水表，判断那些需要通道转账，那些需要账户中心记账
		if(splitList !=null && splitList.size()>0){
			for(OrderLogSplit orderLogSplit : splitList){
				if (SplitStatusEnum.WAIT_SPLIT.getCode().equals(orderLogSplit.getSplitStatus())) {
					galleryList.add(orderLogSplit);
					bookList.add(orderLogSplit);
				}else if(SplitStatusEnum.SPLIT_SUCCESS.getCode().equals(orderLogSplit.getSplitStatus())){
					bookList.add(orderLogSplit);
				}
				if(SplitTypeEnum.REFUND_FUN.getCode().equals(orderLogSplit.getSplitType())){
					funderRefundSplit = orderLogSplit;
				}
			}
		}
/*		log.info("营销退款分账");
		List<OrderLogSplit> list = createMktFeeSplit(orderLogRefund);
		if(list !=null && list.size()>0){
			for (OrderLogSplit split : list){
				if(split.getSplitStatus().equals(SplitStatusEnum.WAIT_SPLIT.getCode())){//已登记
					galleryList.add(split);
					bookList.add(split);
				}
				if(split.getSplitStatus().equals(SplitStatusEnum.SPLIT_SUCCESS.getCode())){
					bookList.add(split);
				}
			}
		}*/
		splitMap.put("galleryList",galleryList);
		splitMap.put("bookList",bookList);
		splitMap.put("loanSplit",funderRefundSplit);

		return splitMap;
	}


	public List<OrderLogSplit> refundPaySplit(OrderLogPay orderLogPay, OrderLogRefund orderLogRefund){
		List<OrderLogSplit> splitList = new ArrayList<>();
		//查询支付的账簿信息 冻结账簿+退款备付金账簿+营销账簿+平台收款账户
		R mchResult = accountManage.queryElecBook(orderLogPay, OrderTypeEnum.REFUND.getCode());//退款
		if (mchResult.isFail()) {
			throw new OrderException("调账户中心查询账簿信息返回结果：{}",mchResult.getMsg());
		}
		List<BookBatchQueryRespDto.ElecBookRespDto> mElecBookList = (List<BookBatchQueryRespDto.ElecBookRespDto>) mchResult.getData();
		BookBatchQueryRespDto.ElecBookRespDto freAcctElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		BookBatchQueryRespDto.ElecBookRespDto mchRefundElecBook = new BookBatchQueryRespDto.ElecBookRespDto();
		BookBatchQueryRespDto.ElecBookRespDto funderElecBook = null;
		for (BookBatchQueryRespDto.ElecBookRespDto elecBook : mElecBookList) {
			switch (elecBook.getBookType()) {
				case "06": //商户冻结账户
					freAcctElecBook = elecBook;
					break;
				case "02":
					mchRefundElecBook = elecBook;
					break;
				case "05":
					funderElecBook = elecBook;
				default:
			}
		}
		//商户收款户分账 生成分账流水 退款备付金-》商户冻结收款户
		BigDecimal refundAmt = orderLogPay.getPayAmt().subtract(orderLogPay.getGalleryFeeAmt());
		OrderLogSplit mchRefund = executePaySplitDetail.splitCreate(SplitTypeEnum.REFUND_MCH.getCode(), refundAmt, orderLogRefund.getRefundId(), mchRefundElecBook, freAcctElecBook);
		/*bookList.add(mchRefund);*/
		splitList.add(mchRefund);
		//若已分账则需等待资方分账 退垫资金额 退款备付金-》资金方账户
		if (funderElecBook != null ) {
			/*galleryList.add(funderRefundSplit);
			bookList.add(funderRefundSplit);*/
			splitList.add(executePaySplitDetail.splitCreate(SplitTypeEnum.REFUND_FUN.getCode(), orderLogPay.getFunderPayAmt(), orderLogRefund.getRefundId(), mchRefundElecBook, funderElecBook));
		}
		return splitList;
	}

	/**
	 * 营销退款分账
	 * @param orderLogRefund
	 * @return
	 */
	public List<OrderLogSplit> createMktFeeSplit(OrderLogRefund orderLogRefund){
		List<OrderLogSplit> mktSplitList = new ArrayList<>();
		//根据订单号查询订单调整表
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("order_id",orderLogRefund.getRefundOriOrderId());
		List<OrderLogAdjust> list = orderLogAdjustService.list(wrapper);
		if(list == null){
			log.info("该订单号【{}】无对应的订单调整信息！",orderLogRefund.getRefundOriOrderId());
			return mktSplitList;
		}

		BookQueryRespDto pyerElecBook  = new BookQueryRespDto();
		//查询营销付款账户
		BookQueryReqDto bookQueryReqDto = new BookQueryReqDto();
		if(RefundTypeEnum.PAY.getCode().equals(orderLogRefund.getRefundType())){
			bookQueryReqDto.setBlngSrcId(orderLogRefund.getMerchantId());
			bookQueryReqDto.setBookType(AcctBookTypeEnum.REFUND_PRE_BOOK.getCode());
		}else if(RefundTypeEnum.REFUND.getCode().equals(orderLogRefund.getRefundType())){
			bookQueryReqDto.setBlngSrcId(orderLogRefund.getFunderId());
			bookQueryReqDto.setBookType(AcctBookTypeEnum.FUNDER_BOOK.getCode());
		}
		log.info("营销查询付款账户信息入参：{}",bookQueryReqDto);
		R<BookQueryRespDto> mchResult = accountFeign.findElecBook(bookQueryReqDto, SecurityConstants.FROM_IN);
		log.info("营销查询付款账户信息出参：{}",mchResult);
		if(mchResult.isFail()){
			throw new OrderException(mchResult.getMsg());
		}
		pyerElecBook = mchResult.getData();
		for (OrderLogAdjust orderLogAdjust: list){
			//查询原分账流水
			QueryWrapper splitWrapper = new QueryWrapper();
			splitWrapper.eq("order_id",orderLogAdjust.getOrderId());
			splitWrapper.eq("adjust_id",orderLogAdjust.getAdjustId());
			OrderLogSplit oriOrderLogSplit = orderLogSplitService.getOne(splitWrapper);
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
			mktSplit.setSplitStatus(SplitStatusEnum.WAIT_SPLIT.getCode());
			if(mktSplit.getPyeeSrcTp().equals(mktSplit.getPyerSrcTp())){
				mktSplit.setSplitStatus(SplitStatusEnum.SPLIT_SUCCESS.getCode());//0-已登记、1-已分账、2-已记账
			}
			if(mktSplit.getSplitAmt().compareTo(BigDecimal.ZERO)<=0){
				mktSplit.setSplitStatus(SplitStatusEnum.ACCT_SUCCESS.getCode());
			}
			log.info("登记分账信息表-营销分账实体参数：{}",mktSplit);
			if(!orderLogSplitService.saveInfo(mktSplit)){
				throw new OrderException("登记营销分账信息失败");
			}
			mktSplitList.add(mktSplit);
		}
		return mktSplitList;
	}

}
