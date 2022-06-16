package com.sunyard.woopay.service.order.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustRefundApplyReqDto;
import com.sunyard.woopay.credit.dto.req.MchRefundNotifyReqDto;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.data.mapper.OrderLogRefundMapper;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.BookQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.BookBatchQueryRespDto;
import com.sunyard.woopay.service.account.dto.resp.BookQueryRespDto;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.manager.AccountManage;
import com.sunyard.woopay.service.order.manager.ExecutePaySplitDetail;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:退款分账
 * @Auther: li.xiang
 * @create: 2021/12/20
 */
@Slf4j
@Service
@AllArgsConstructor
public class RefundSplitSchedule {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private PaySplitSchedule paySplitSchedule;

	@Autowired
	private ExecutePaySplitDetail executePaySplitDetail;

	@Autowired
	private IntoFeign intoFeign;

	@Autowired
	private AccountServiceFeign accountFeign;

	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

	@Autowired
	OrderLogRefundMapper orderLogRefundMapper;

	private final OrderLogAdjustService orderLogAdjustService;
	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogSplitService orderLogSplitService;
	/**
	 * 执行退款分账
	 */
	@XxlJob("refundSplitHandler")
	public void refundSplitSchedule(){
		log.info("退款分账定时任务开始：");
		List<OrderLogRefund> orderLogRefundList = orderLogRefundMapper.getWaitRefundSplitOrder(LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),LocalDateTime.now().minus( 5, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		//List<OrderLogRefund> orderLogRefundList = orderLogRefundService.queryByOrderStatus(RefundStatusEnum.WAIT_REFUND.getCode(),SplitStatusEnum.WAIT_SPLIT.getCode(),null,null);
		if(orderLogRefundList.isEmpty()){
			log.info("未查询到待退款的订单列表！");
			return;
		}
		for(OrderLogRefund orderLogRefund : orderLogRefundList){
			try {
				execteRefundSplit(orderLogRefund);
			}catch (Exception e){
				log.error("当前退款订单号【{}】分账失败",orderLogRefund.getRefundId(),e);
				sendRefundExceToMessage(orderLogRefund.getRefundId(),e.getMessage());
				XxlJobHelper.log(e);
			}
		}
	}

	@Klock(keys = {"#orderLogRefund.refundId"})
	public void execteRefundSplit(OrderLogRefund orderLogRefund){
		log.info("退款订单号：【{}】开始退款分账",orderLogRefund.getRefundId());
		//1.根据源支付订单号，源外部订单号查询支付订单流水号
		OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(orderLogRefund.getRefundOriOrderId(),"");
		//2.原支付订单必须先记账完成，才能开始退款分账
		if(!ChargeOffStatusEnum.ACCT_SUCCESS.getCode().equals(orderLogPay.getChargeOffStatus())){
			log.info("原交易订单未记账成功，等待记账成功后再处理！");
			return;
		}
		//3.原支付订单必须先分账完成，才能开始退款分账
		if(!SplitStatusEnum.ACCT_SUCCESS.getCode().equals(orderLogPay.getSplitStatus())){
			log.info("原交易订单未分账成功，等待分分账成功后再处理！");
			return;
		}
		if(RefundTypeEnum.PAY.getCode().equals(orderLogRefund.getRefundType())){
			//退支付分账检查
			refundPayCheck(orderLogRefund);
			//退支付分账
			refundPaySplit(orderLogPay,orderLogRefund);
		}else if(RefundTypeEnum.REFUND.getCode().equals(orderLogRefund.getRefundType())){
			//退还款分账检查
			refundRepayCheck(orderLogRefund);
			//退还款分账Re
			refundRePaySplit(orderLogPay,orderLogRefund);
		}
	}

	/**
	 *退还款分账
	 * 1.退营销
	 * @param orderLogRefund
	 */
	public void refundRePaySplit(OrderLogPay orderLogPay, OrderLogRefund orderLogRefund){
		//通道余额转账参数列表
		List<OrderLogSplit> gallerySplitList = new ArrayList<>();
		//账户中心记账列表
		List<OrderLogSplit> bookSplitList = new ArrayList<>();
		createRepayMktFeeSplit(orderLogRefund,gallerySplitList,bookSplitList);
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
				throw new OrderException("调账户中心冻结退款金额失败！");
			}
			//批量更新分账信息表的记账状态： 已记账
			orderLogSplitService.updateBatchSplitInfo(bookSplitList, SplitStatusEnum.ACCT_SUCCESS.getCode());
		}
		//更新退款订单表的记账状态为：已记账
		orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), "", SplitStatusEnum.ACCT_SUCCESS.getCode(),"","");
		//若资方放款成功则需要通知信贷中心，商户退款成功
	}
    /**
	 *退支付分账
	 * 1.冻结退款金额
	 * 2.退资方
	 * 3.退营销
	 * @param orderLogRefund
	 */
	public void refundPaySplit(OrderLogPay orderLogPay, OrderLogRefund orderLogRefund){
		//更新退款订单表分账状态为：分账中
		updateRefundSplitStatus(orderLogRefund);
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
		//账户中心记账列表
		List<OrderLogSplit> freeBookSplitList = new ArrayList<>();
		//商户收款户分账 生成分账流水 商户在途账户-》商户冻结收款户
		BigDecimal refundAmt = orderLogPay.getOrderSumAmt().subtract(orderLogPay.getGalleryFeeAmt());
		OrderLogSplit mchRefund = executePaySplitDetail.splitCreate(SplitTypeEnum.REFUND_MCH.getCode(), refundAmt, orderLogRefund.getRefundId(), mchTheWayElecBook, freeAcctElecBook);
		freeBookSplitList.add(mchRefund);
		boolean flag = accountManage.tradeAcctSplit(freeBookSplitList);
		if(!flag){
			throw new OrderException("调账户中心冻结退款金额失败！");
		}
		//批量更新分账信息表的记账状态： 已记账
		orderLogSplitService.updateBatchSplitInfo(freeBookSplitList, SplitStatusEnum.ACCT_SUCCESS.getCode());

		//通道余额转账参数列表
		List<OrderLogSplit> gallerySplitList = new ArrayList<>();
		//账户中心记账列表
		List<OrderLogSplit> bookSplitList = new ArrayList<>();
		OrderLogSplit funderRefundSplit = null;
		//若已分账则需等待资方分账 退垫资金额 商户在途账户-》资金方账户
		if (funderElecBook != null ) {
			OrderLogSplit fundSplit = executePaySplitDetail.splitCreate(SplitTypeEnum.REFUND_FUN.getCode(), orderLogPay.getFunderPayAmt(), orderLogRefund.getRefundId(), freeAcctElecBook, funderElecBook);
			gallerySplitList.add(fundSplit);
			bookSplitList.add(fundSplit);
			funderRefundSplit = fundSplit;
		}
		createPayMktFeeSplit(orderLogRefund,freeAcctElecBook,gallerySplitList,bookSplitList);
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
				throw new OrderException("调账户中心冻结退款金额失败！");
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
	 * 退支付单检查
	 * 1.还款通知是否成功
	 * 2.退款申请
	 * @param orderLogRefund
	 * @return
	 */
	public boolean refundPayCheck(OrderLogRefund orderLogRefund){
		// 根据 父退款订单号+退款类型为退还款 查询所有还款退款订单
		QueryWrapper<OrderLogRefund> refundQueryWrapper = new QueryWrapper<>();
		refundQueryWrapper.eq("PRNT_REFUND_ID", orderLogRefund.getPrntRefundId());
		refundQueryWrapper.eq("REFUND_TYPE", RefundTypeEnum.REFUND.getCode());
		List<OrderLogRefund> repayRefundOrderList = orderLogRefundService.list(refundQueryWrapper);
		log.info("repayRefundOrderList:{}",repayRefundOrderList);
		//当退款有还款订单 && 还款订单未做向资方申请退款
		if(!repayRefundOrderList.isEmpty() && RefundApplyStatusEnum.NO_APPLY.getCode().equals(orderLogRefund.getRefundApplyStatus())){
			boolean flag = true;
			//查询源还款订单是否还款通知资方成功
			BigDecimal applyAmount = BigDecimal.ZERO;
			//遍历 需要退款分账的退款订单 计算总还款金额
			for (OrderLogRefund subRepayRefundOrder: repayRefundOrderList) {
				log.info("查询源还款订单是否还款通知资方成功");
				OrderLogPay oriPay = orderLogPayService.getById(subRepayRefundOrder.getRefundOriOrderId());
				if(null != oriPay && RepayNotifyStatusEnum.NO_NOTIFY.getCode().equals(oriPay.getRepayNotifyStatus())){
					flag = false;
					log.info("该还款订单还未通知资方还款成功，等待通知成功后处理");
					continue;
				}
				applyAmount = applyAmount.add(subRepayRefundOrder.getOrderSumAmt());
			}
			if(!flag){
				return false;
			}
			CustRefundApplyReqDto custRefundApplyReqDto = new CustRefundApplyReqDto();
			custRefundApplyReqDto.setOrderId(orderLogRefund.getRefundOriOrderId());
			custRefundApplyReqDto.setRefundAmt(applyAmount.toString());
			log.info("调信贷-客户退款申请入参：{}",custRefundApplyReqDto);
			R result = intoFeign.custRefundApply(custRefundApplyReqDto, SecurityConstants.FROM_IN);
			log.info("调信贷-客户退款申请出参：{}",result);
			if (result.isFail()) {
				log.error("调信贷-客户退款申请失败：{} 退款订单号{} ", result.getMsg(),orderLogRefund.getRefundId());
				throw new OrderException("调信贷-客户退款申请失败："+result.getMsg()+" 退款订单号"+orderLogRefund.getRefundId());
			}
			//更新客户向资方退款申请状态 -已申请
			OrderLogRefund upApplySts = new OrderLogRefund();
			upApplySts.setRefundId(orderLogRefund.getRefundId());
			upApplySts.setRefundApplyStatus(RefundApplyStatusEnum.APPLYED.getCode());
			orderLogRefundService.updateById(upApplySts);
		}
		return true;
	}

	/**
	 * 退还款检查
	 * 1.退支付单分账是否完成
	 * @param orderLogRefund
	 * @return
	 */
	public boolean refundRepayCheck(OrderLogRefund orderLogRefund){
		QueryWrapper<OrderLogRefund> refundQueryWrapper = new QueryWrapper<>();
		refundQueryWrapper.eq("PRNT_REFUND_ID", orderLogRefund.getPrntRefundId());
		refundQueryWrapper.eq("REFUND_TYPE", RefundTypeEnum.PAY.getCode());
		OrderLogRefund payRefund = orderLogRefundService.getOne(refundQueryWrapper);
		if(payRefund == null){
			log.error("未查询到原还款订单对应的支付退款订单，分账失败， 退款订单号：{} ",orderLogRefund.getRefundId());
			throw new OrderException("未查询到原还款订单对应的支付退款订单，分账失败");
		}
		if(!SplitStatusEnum.ACCT_SUCCESS.getCode().equals(payRefund.getSplitStatus())){
			log.error("退支付单未分账成功，等待退支付单分账成功后再分账，退款订单号：{} ",orderLogRefund.getRefundId());
			return false;
		}
		return true;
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
	 * 发送异常至消息中心dto
	 * @return
	 */
	public void sendRefundExceToMessage(String refundId,String errorMsg){
		//调消息中心通知
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		messageNotifyRequestDto.setEventId("EventId_00027");
		EventParam eventParam = new EventParam();
		Map<String,Object> map = new HashMap();
		//日期
		String nowDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		map.put("year", nowDate.substring(0,4));
		map.put("month",nowDate.substring(4,6));
		map.put("day",nowDate.substring(6,8));
		map.put("refundId",refundId);
		map.put("errorMsg", errorMsg);
		eventParam.setTemplateParam(map);
		messageNotifyRequestDto.setEventParam(eventParam);
		log.info("退款通知消息中心【异常通知】入参：{}",messageNotifyRequestDto);
		R resultMess = messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
		log.info("退款通知消息中心【异常通知】出参：{}",resultMess);
		if(!resultMess.isSuccess()){
			log.error("发消息中心失败");
		}

	}


	/**
	 * 营销退款分账
	 * @param orderLogRefund
	 * @param gallerySplitList
	 * @param bookSplitList
	 */
	public void createPayMktFeeSplit(OrderLogRefund orderLogRefund,BookBatchQueryRespDto.ElecBookRespDto pyerElecBook, List<OrderLogSplit> gallerySplitList, List<OrderLogSplit> bookSplitList){
		//根据订单号查询订单调整表
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("order_id",orderLogRefund.getRefundOriOrderId());
		List<OrderLogAdjust> list = orderLogAdjustService.list(wrapper);
		if(list == null){
			log.info("该支付订单号【{}】无对应的订单调整信息！",orderLogRefund.getRefundOriOrderId());
			return;
		}
		//查询营销付款账户
	/*	BookQueryRespDto pyerElecBook  = new BookQueryRespDto();
		if(RefundTypeEnum.PAY.getCode().equals(orderLogRefund.getRefundType())){
			//查询营销付款账户
			BookQueryReqDto bookQueryReqDto = new BookQueryReqDto();
			bookQueryReqDto.setBlngSrcId(orderLogRefund.getMerchantId());
			bookQueryReqDto.setBookType(AcctBookTypeEnum.FREE_BOOK.getCode());
			log.info("营销查询付款账户信息入参：{}",bookQueryReqDto);
			R<BookQueryRespDto> mchResult = accountFeign.findElecBook(bookQueryReqDto, SecurityConstants.FROM_IN);
			log.info("营销查询付款账户信息出参：{}",mchResult);
			if(mchResult.isFail()){
				throw new OrderException(mchResult.getMsg());
			}
			pyerElecBook = mchResult.getData();
		}*/
		for (OrderLogAdjust orderLogAdjust: list){
			//查询原分账流水
			QueryWrapper splitWrapper = new QueryWrapper();
			splitWrapper.eq("order_id",orderLogAdjust.getOrderId());
			splitWrapper.eq("adjust_id",orderLogAdjust.getAdjustId());
			OrderLogSplit oriOrderLogSplit = orderLogSplitService.getOne(splitWrapper);
	/*		if(RefundTypeEnum.REFUND.getCode().equals(orderLogRefund.getRefundType())){
				pyerElecBook.setBlngSrcId(oriOrderLogSplit.getPyeeId());
				pyerElecBook.setBlngSrcTp(oriOrderLogSplit.getPyeeSrcTp());
				pyerElecBook.setBookNo(oriOrderLogSplit.getPyeeBookNo());
				pyerElecBook.setAcctNo(oriOrderLogSplit.getPyeeAcctNo());
				pyerElecBook.setAcctName(oriOrderLogSplit.getPyeeName());
				pyerElecBook.setOutUserId(oriOrderLogSplit.getPyeeOutAcctNo());
			}*/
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
