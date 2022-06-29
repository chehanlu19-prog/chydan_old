package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustBorrowCancelReqDto;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.credit.dto.req.RepaymentPlanCreateReqDto;
import com.sunyard.woopay.credit.dto.req.UpdatePaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.credit.dto.resp.LoanNotifyRespDto;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.service.channel.dto.notify.PayNotifyDto;
import com.sunyard.woopay.service.order.dto.req.PayResultnNotifyReqDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.schedule.PayLoanSchedule;
import com.sunyard.woopay.service.order.service.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description: 支付结果通知相关服务
 * @Auther: li.xiang
 * @create: 2021/12/1
 */
@Slf4j
@Service
@AllArgsConstructor
public class PayNotifyManager {

	@Autowired
	private IntoFeign intoFeign;

	@Autowired
	private PayOrderMessage payOrderMessage;

	@Autowired
	private AdjustReturnManage adjustReturnManage;

	@Autowired
	private PayLoanSchedule payLoanSchedule;

	@Autowired
	private DataboardManager databoardManager;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogGalleryService orderLogGalleryService;
	private final OrderLogAdjustService orderLogAdjustService;

	@Autowired
	private OrderContractInfoManager orderContractInfoManager;

	@RabbitListener(bindings = @QueueBinding(
			key = "${mq.config.pay_notify.queue.routeKey}",
			value = @Queue(value = "${mq.config.pay_notify.queue.name}", durable = "true"),
			exchange = @Exchange(name = "${mq.config.exchange.name}", type = "x-delayed-message", arguments = @Argument(name = "x-delayed-type", value = "direct"))))
	@RabbitHandler
	public void getPayResultNotify(Message message, Channel channel) throws IOException {
		log.info("接收到支付结果通知消息:{}",new String(message.getBody()));
		MessageDto messageDto = JSONUtil.toBean(new String(message.getBody()),MessageDto.class);
		PayNotifyDto payNotifyDto =JSONUtil.toBean(messageDto.getMessageData(),PayNotifyDto.class);
		try {
			PayResultnNotifyReqDto reqDto = new PayResultnNotifyReqDto();
			if("30".equals(payNotifyDto.getStatus())){
				reqDto.setOrderStatus("3");
			}else if("40".equals(payNotifyDto.getStatus())){
				reqDto.setOrderStatus("4");
			}else if("50".equals(payNotifyDto.getStatus())){
				reqDto.setOrderStatus("5");
			}

			reqDto.setRespMsg(payNotifyDto.getResponseMessage());
			reqDto.setRespCode(payNotifyDto.getResponseCode());
			reqDto.setPayAmt(new BigDecimal(payNotifyDto.getAmount()));
			reqDto.setGalleryPayNo(payNotifyDto.getTxSN());
			reqDto.setResponseTime(payNotifyDto.getResponseTime());
			reqDto.setOrderId(payNotifyDto.getOrderNo());
			payResultnNotify(reqDto);
			// 确认消息，从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
		} catch (Exception e) {
			//重新回到队列
			//requeue =true 重回队列，false 丢弃
			channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
		}
	}
	/**
	 * 支付结果通知
	 * 1.入参校验
	 * 2.更新支付订单流水表和订单支付通道流水表的订单状态
	 * 3.如果支付失败，则调信贷中心，额度接除冻结
	 * 4.调消息中心，通知商户或者woopay支付结果
	 * @param reqDto
	 * @return
	 */
	@Klock(keys = {"#reqDto.orderId"})
	public R payResultnNotify(PayResultnNotifyReqDto reqDto) {
		try {
			log.info("收到支付结果通知入参：{}",reqDto);
			reqDto.validateParam();
			OrderLogGallery orderLogGallery=orderLogGalleryService.getById(reqDto.getGalleryPayNo());
			if(orderLogGallery==null){
				log.info("未查询到通道支付流水！");
				return R.failed("未查询到通道支付流水");
			}
			if(!GalleryOrderStatusEnum.PAYTING.getCode().equals(orderLogGallery.getTrxStatus())&&!GalleryOrderStatusEnum.WAIT_PAY.getCode().equals(orderLogGallery.getTrxStatus())){
				log.info("该通道流水已经交易完成");
				return R.ok("该通道流水已经交易完成");
			}
			OrderLogPay orderLogPay = orderLogPayService.queryByOrderId(orderLogGallery.getOrderId(),null);
			if(orderLogPay==null){
				log.info("未查询到支付订单！");
				return R.failed("未查询到支付订单");
			}
			if(!OrderStatusEnum.PAYING.getCode().equals(orderLogPay.getOrderStatus())&&!OrderStatusEnum.WAIT_PAY.getCode().equals(orderLogPay.getOrderStatus())){
				log.info("该支付流水已经交易完成");
				return R.ok("该支付流水已经交易完成");
			}
			//如果订单支付场景和业务类型为还款
			if(BizTypeEnum.REPAY.getCode().equals(orderLogPay.getBizType()) && "04".equals(orderLogPay.getBizScenes())){
				log.info("更新还款订单支付流水表，和还款订单支付通道流水表的订单状态，实付金额");
				repayResultHandle(reqDto, orderLogPay);
				return R.ok();
			}
			log.info("更新订单支付流水表，和订单支付通道流水表的订单状态，实付金额");
			updataStatus(reqDto,orderLogPay);
			OrderLogPay creditOrdPay = new OrderLogPay();
			boolean successFlag = reqDto.getOrderStatus().equals(OrderStatusEnum.PAY_SUCCESS.getCode()) ? true:false;
			if(!successFlag){
				//调信贷解除额度冻结
				creditQuotaChange(orderLogPay);
				//更新订单表额度冻结状态
				creditOrdPay.setQuotaUpdateStatus(QuotaChangeEnum.DISMISS.getCode());
				//分期付的支付订单关闭时，发借款申请取消通知
				log.info("订单【"+orderLogPay.getOrderId()+"】关闭时，开始进行借款申请取消通知发送！");
				if(orderLogPay.getBizType().equals(BizTypeEnum.STAGE.getCode())){
					CustBorrowCancelReqDto custBorrowCancelReqDto = new CustBorrowCancelReqDto();
					custBorrowCancelReqDto.setOrderId(orderLogPay.getOrderId());
					R r1 = intoFeign.borrowCancel(custBorrowCancelReqDto,SecurityConstants.FROM_IN);
					if(r1.isFail()){
						log.info("订单【"+orderLogPay.getOrderId()+"】关闭时，借款申请取消通知发送失败！");
					}else {
						log.info("订单【"+orderLogPay.getOrderId()+"】关闭时，借款申请取消通知发送成功！");
					}
				}
				//查询该订单是否有营销 如果有营销就关闭营销
				updateAdjustOrder(orderLogPay);
			}
			//todo 调消息中心，通知商户或者woopay支付结果
			if(successFlag) {
				//支付成功发送短信
				payOrderMessage.sendToMessageNotify(orderLogPay);
				//若存在营销，调小程序：订单支付成功通知接口
				adjustReturnManage.notifyMkt(orderLogPay.getOrderId(),AdjustAcctStatusEnum.ADJUSTED.getCode());
			}
			if(successFlag && BizTypeEnum.STAGE.getCode().equals(orderLogPay.getBizType())){
				RepaymentPlanCreateReqDto repayReqDto = loanNotifyReqDto(orderLogPay,orderLogGallery);
				log.info("调【信贷中心】生成借据还款计划及额度扣除服务入参：{}",repayReqDto);
				R result = intoFeign.planCreat(repayReqDto,SecurityConstants.FROM_IN);
				log.info("调【信贷中心】生成借据还款计划及额度扣除服务出参：{}",result);
				if (!result.isSuccess()){
					throw new OrderException("调【信贷中心】生成借据还款计划及额度扣除服务失败：{}",result.getMsg());
				}
				LoanNotifyRespDto loanNotifyRespDto = ConvertUtils.convertData(result.getData(),LoanNotifyRespDto.class);
				//因为支付结果查询的时候未生成借据及还款计划的时候，会去生成借据及还款计划，所以这边要判断是否已经生成
				if("20001".equals(loanNotifyRespDto.getResultCode())){
					log.info("该订单已经生成借据及还款计划还款");
				}
				//更新订单表额度冻结状态 //00 额度冻结、01 取消冻结、02 额度扣除
				creditOrdPay.setQuotaUpdateStatus(QuotaChangeEnum.DEDUCT.getCode());
				creditOrdPay.setIouId(loanNotifyRespDto.getIouId());
				creditOrdPay.setIouSumAmt(orderLogPay.getFunderPayAmt());
				//1 全额无借据、2 未生成、3 已生成
				creditOrdPay.setIouCreateStatus("3");

				//执行放款
				log.info("支付成功，借据生成成功，执行放款");
				payLoanSchedule.payFunderLoan(orderLogPay);

				// 新增：支付成功，生成合同
				log.info("支付成功，开始签署合同。");
				orderContractInfoManager.signContract(orderLogPay.getOrderId(), reqDto.getResponseTime());

			}
			//更新订单表的额度变更状态
			creditOrdPay.setOrderId(orderLogPay.getOrderId());
			creditOrdPay.setUpdatedTime(LocalDateTime.now());
			//商家分账金额
			BigDecimal spiltAmt = orderLogPay.getPlatFeeAmt().add(orderLogPay.getGalleryFeeAmt()).add(orderLogPay.getRefundPreAmt());
			//商家到账金额
			creditOrdPay.setMerchantActualAmt(orderLogPay.getOrderSumAmt().subtract(spiltAmt));
			log.info("更新支付订单流水表的额度变更状态入参:{}",creditOrdPay);
			if(!orderLogPayService.updateById(creditOrdPay)){
				log.info("更新支付订单流水表的额度变更状态失败！");
			}
/*			if(successFlag){//支付成功发送短信
				//若存在营销，调小程序：订单支付成功通知接口
				payOrderMessage.sendToMessageNotify(orderLogPay);
			}*/
			return R.ok();
		} catch (Exception e) {
			log.error("支付结果通知失败！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}


	/**
	 * 更新支付通道流水表和订单支付流水表
	 * 并查询订单信息
	 * @param reqDto
	 * @return
	 */
	@Transactional(rollbackFor = {Exception.class} )
	public void updataStatus(PayResultnNotifyReqDto reqDto,OrderLogPay ordPay) {
		OrderLogGallery orderLogGallery = new OrderLogGallery();
		/*if(!OrderStatusEnum.PAY_SUCCESS.getCode().equals(reqDto.getOrderStatus())){
			orderLogGallery.setTrxStatus(GalleryOrderStatusEnum.PAY_FAILD.getCode());//3 已支付、4支付失败
		}else{
			orderLogGallery.setTrxStatus(reqDto.getOrderStatus());//3 已支付、4支付失败
		}*/
		orderLogGallery.setTrxStatus(reqDto.getOrderStatus());//3 已支付、4支付失败 5 订单关闭
		orderLogGallery.setActualAmt(reqDto.getPayAmt());
		orderLogGallery.setGalleryOrderId(reqDto.getGalleryPayNo());
		orderLogGallery.setTrxPayTime(reqDto.getResponseTime());
		orderLogGallery.setRespCode(reqDto.getRespCode());
		orderLogGallery.setRespMsg(reqDto.getRespMsg());
		log.info("更新支付通道流水表状态入参：{}",orderLogGallery);
		if(!orderLogGalleryService.updateByOrderInfo(orderLogGallery)){
			throw new OrderException("更新支付通道流水表失败");
		}

		OrderLogPay orderLogPay = new OrderLogPay();
		orderLogPay.setOrderId(ordPay.getOrderId());
		orderLogPay.setOrderStatus(reqDto.getOrderStatus());
		orderLogPay.setOrderStatusDesc(reqDto.getRespMsg());
		orderLogPay.setPayAmt(reqDto.getPayAmt());
		orderLogPay.setRespCode(reqDto.getRespCode());
		orderLogPay.setRespMsg(reqDto.getRespMsg());
		orderLogPay.setOrderPayTime(reqDto.getResponseTime());
		if(BizTypeEnum.ALL.getCode().equals(ordPay.getBizType())){
			orderLogPay.setRepayStatus(RepayStatusEnum.NO_REPAY.getCode());
		}else if(BizTypeEnum.STAGE.getCode().equals(ordPay.getBizType())){
			orderLogPay.setRepayStatus(RepayStatusEnum.WAIT_REPAY.getCode());
		}
		if(reqDto.getOrderStatus().equals(OrderStatusEnum.PAY_SUCCESS.getCode())){
			orderLogPay.setTradingDate(reqDto.getResponseTime().substring(0,8));
			orderLogPay.setTradingTime(reqDto.getResponseTime().substring(8,14));
		}
		log.info("更新支付订单流水表的支付状态入参:{}",orderLogPay);
		if(!orderLogPayService.updateById(orderLogPay)){
			throw new OrderException("更新支付通道流水表失败");
		}
	}

	/**
	 * 更新还款通道流水表和还款订单支付流水表
	 * 并查询订单信息
	 * @param reqDto
	 * @return
	 */
	public void repayResultHandle(PayResultnNotifyReqDto reqDto,OrderLogPay ordPay) {
		//父单支付成功标志
		boolean flag = reqDto.getOrderStatus().equals(OrderStatusEnum.PAY_SUCCESS.getCode());
		boolean loanSucc = true;//源支付单放款成功标志
		OrderLogGallery orderLogGallery = new OrderLogGallery();
		/*if(!flag){
			orderLogGallery.setTrxStatus(GalleryOrderStatusEnum.PAY_FAILD.getCode());//3 已支付、4支付失败
		}else{
			orderLogGallery.setTrxStatus(reqDto.getOrderStatus());//3 已支付、4支付失败
		}*/
		orderLogGallery.setTrxStatus(reqDto.getOrderStatus());//3 已支付、4支付失败 5 订单关闭
		orderLogGallery.setActualAmt(reqDto.getPayAmt());
		orderLogGallery.setGalleryOrderId(reqDto.getGalleryPayNo());
		orderLogGallery.setTrxPayTime(reqDto.getResponseTime());
		orderLogGallery.setRespCode(reqDto.getRespCode());
		orderLogGallery.setRespMsg(reqDto.getRespMsg());
		log.info("更新还款支付通道流水表状态入参：{}",orderLogGallery);
		if(!orderLogGalleryService.updateByOrderInfo(orderLogGallery)){
			throw new OrderException("更新还款支付通道流水表失败");
		}

		//调信贷接口更新还款计划表
		UpdatePaymentPlanReqDto updatePaymentPlanReqDto = new UpdatePaymentPlanReqDto();
		List<UpdatePaymentPlanReqDto.RepayPlanList> repayPlanList = new ArrayList<>();
		List<OrderLogPay> repaymentPlanUpdateOrders = new ArrayList<>();
		//通过订单号查询还款订单列表
		QueryWrapper Wrapper = new QueryWrapper();
		Wrapper.eq("prnt_order_id",ordPay.getOrderId());
		List<OrderLogPay> orderLogList =orderLogPayService.list(Wrapper);
		for (OrderLogPay orderLogPay:orderLogList ) {
			OrderLogPay updatePayOrder = new OrderLogPay();
			updatePayOrder.setOrderId(orderLogPay.getOrderId());
			updatePayOrder.setOrderStatus(reqDto.getOrderStatus());
			updatePayOrder.setOrderStatusDesc(reqDto.getRespMsg());
//			updatePayOrder.setPayAmt(reqDto.getPayAmt());
			updatePayOrder.setRespCode(reqDto.getRespCode());
			updatePayOrder.setRespMsg(reqDto.getRespMsg());
			updatePayOrder.setOrderPayTime(reqDto.getResponseTime());
			if(reqDto.getOrderStatus().equals(OrderStatusEnum.PAY_SUCCESS.getCode())){
				updatePayOrder.setRepayStatus(RepayStatusEnum.REPAY_SUCCESS.getCode());
				updatePayOrder.setTradingDate(reqDto.getResponseTime().substring(0,8));
				updatePayOrder.setTradingTime(reqDto.getResponseTime().substring(8,14));
			}
			log.info("更新还款支付订单流水表的支付状态入参:{}",updatePayOrder);
			if(!orderLogPayService.updateById(updatePayOrder)){
				throw new OrderException("更新还款支付通道流水表失败");
			}
			//判断父单，如果还款成功则更新还款计划
			if(flag){
				//如果支付成功，更新信贷
				if(!orderLogPay.getOrderId().equals(orderLogPay.getPrntOrderId())){
					UpdatePaymentPlanReqDto.RepayPlanList repayPlan = new UpdatePaymentPlanReqDto.RepayPlanList();
					repayPlan.setRepayPlanId(orderLogPay.getRepayPlanId());
					repayPlan.setRepayAmt(String.valueOf(orderLogPay.getPayAmt()));
					repayPlan.setGalleryOrderId(reqDto.getGalleryPayNo());
					repayPlan.setRepayOrderId(orderLogPay.getOrderId());
					repayPlan.setTransTime(updatePayOrder.getTradingDate()+updatePayOrder.getTradingTime());
					repayPlanList.add(repayPlan);
					//临时存放通道支付流水号
					orderLogPay.setReserve2(reqDto.getGalleryPayNo());
					repaymentPlanUpdateOrders.add(updatePayOrder);

					log.info("查询源支付订单");
					OrderLogPay oriPay = orderLogPayService.getById(orderLogPay.getRepayOriOrderId());
					if(null == oriPay || !FunderPayStatusEnum.NOTIFY_SUCCESS.getCode().equals(oriPay.getFunderPayStatus())){
						loanSucc = false;
					}
					//若存在营销，调小程序：订单支付成功通知接口
					adjustReturnManage.repayNotifyMkt(orderLogPay.getOrderId(),orderLogPay.getPrntOrderId(),AdjustAcctStatusEnum.ADJUSTED.getCode());
				}
			}else{
				if(!orderLogPay.getOrderId().equals(orderLogPay.getPrntOrderId())){
					//查询该订单是否有营销 如果有营销就关闭营销
					updateAdjustOrder(orderLogPay);
				}
			}
		}

		//还款成功，更新信贷还款计划
		if(flag && null != repayPlanList && repayPlanList.size()>0){
			log.info("当该还款订单支付成功后，调信贷更新还款计划及借据");
			updatePaymentPlanReqDto.setRepayPlanList(repayPlanList);
			//源支付订单放款成功则通知信贷
			if(loanSucc){
				updatePaymentPlanReqDto.setLoanStatus("Y");//放款通知状态
			}
			log.info("调信贷中心更新借据及还款计划入参：{}",updatePaymentPlanReqDto);
			R res = intoFeign.repaymentPlanUpdate(updatePaymentPlanReqDto,SecurityConstants.FROM_IN);
			log.info("调信贷中心更新借据及还款计划出参：{}",res);
			if(res.isSuccess()){
				//根据调信贷中心更新借据及还款计划结果更新其调信贷中心更新借据及还款计划结果标志
				orderLogPayService.updateRepaymentPlanUpdateFlag(repaymentPlanUpdateOrders,RepaymentPlanUpdateFlagEnum.SUCCESS.getCode(),null);
				//还款通知资方成功 更新还款通知状态
				if(null != res.getData()){
					orderLogPayService.updateRepaymentPlanUpdateFlag(repaymentPlanUpdateOrders,null,RepayNotifyStatusEnum.NOTIFIED.getCode());
				}
			}else{
				orderLogPayService.updateRepaymentPlanUpdateFlag(repaymentPlanUpdateOrders,RepaymentPlanUpdateFlagEnum.FAIL.getCode(),null);
				log.error("调信贷中心更新借据及还款计划失败,父还款订单编号：【{}】",ordPay.getOrderId());
			}
		}

/*		if(!flag){
			List<OrderLogAdjust> list = orderLogAdjustService.queryByOrderId(ordPay.getOrderId());
			if (!list.isEmpty()) {
				log.info("订单【"+ordPay.getOrderId()+"】关闭时，开始进行优惠券回退！");
				R r = adjustReturnManage.adjustReturn(ordPay.getOrderId());
				if(r.isSuccess()){
					log.info("订单【"+ordPay.getOrderId()+"】关闭时，优惠券回退发送成功！");
					orderLogAdjustService.returnByOrderId(ordPay.getOrderId());
				}else {
					log.info("订单【"+ordPay.getOrderId()+"】关闭时，优惠券回退发送失败！");
				}
			}
		}*/


	}

	/**
	 * 支付失败则调信贷中心解除冻结
	 * 支付成功则生成还款计划及借据，扣除额度
	 * @param ordPay
	 * @return
	 */
	public void creditQuotaChange(OrderLogPay ordPay) {
		if(ordPay.getQuotaUpdateStatus().equals(QuotaChangeEnum.DISMISS.getCode())){
			log.info("已对该笔订单进行额度解冻，不再调信贷系统！");
			return;
		}
		QuotaChangeReqDto changeReqDto = new QuotaChangeReqDto();
		changeReqDto.setChangeAmout(ordPay.getFunderPayAmt());
		changeReqDto.setCustomerId(ordPay.getCustomerId());
		changeReqDto.setMerchantId(ordPay.getMerchantId());
		changeReqDto.setChangeType(QuotaChangeEnum.DISMISS.getCode());
		changeReqDto.setOrderId(ordPay.getOrderId());
		changeReqDto.setPayScenes(ordPay.getBizScenes());
		log.info("调信贷中心解除冻结入参:{}",changeReqDto);
		R result = intoFeign.quotaChange(changeReqDto, SecurityConstants.FROM_IN);
		if(result.isFail()){
			log.info("调信贷中心解除冻结服务失败原因：【{}】",result.getMsg());
			//throw new OrderException("调信贷中心解除冻结服务失败原因"+result.getMsg());
		}
	}

	public RepaymentPlanCreateReqDto loanNotifyReqDto(OrderLogPay orderLogPay, OrderLogGallery orderLogGallery){
		//生成还款计划
		RepaymentPlanCreateReqDto repayReqDto = new RepaymentPlanCreateReqDto();
		BeanUtils.copyProperties(orderLogPay,repayReqDto);
		repayReqDto.setGalleryName("");
		repayReqDto.setGalleryOrderId(orderLogGallery.getGalleryOrderId());
		repayReqDto.setBorrowDate(orderLogPay.getCreatedTime().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		repayReqDto.setLoanAmt(orderLogPay.getFunderPayAmt().toString());
		JSONUtil.toJsonStr(orderLogPay.getStageInfo());
		//分期信息
		if(StringUtils.isNotEmpty(orderLogPay.getStageInfo())){
			List<CaclStageRuleRespDto.RepayListDto> stageInfoDtos = JSONUtil.toList(orderLogPay.getStageInfo(), CaclStageRuleRespDto.RepayListDto.class);
			repayReqDto.setRepayList(stageInfoDtos);
		}
		return repayReqDto;
	}

	/**
	 * 如果该订单存在营销，更新调整订单为已关闭
	 * @param ordPay
	 * @return
	 */
	public R updateAdjustOrder(OrderLogPay ordPay) {
		log.info("查询关闭订单是否存在营销");
		List<OrderLogAdjust> logAdjustList = orderLogAdjustService.AdjustMktIdList(ordPay.getOrderId());
		if (!logAdjustList.isEmpty()) {
			log.info("该订单存在营销，关闭营销订单");
			for (OrderLogAdjust logAdjust : logAdjustList) {
				log.info("订单【" + ordPay.getOrderId() + "】关闭时，更新调整订单为已关闭！");
				OrderLogAdjust updateAdjust = new OrderLogAdjust();
				updateAdjust.setAdjustId(logAdjust.getAdjustId());
//				updateAdjust.setOrderId(ordPay.getOrderId());
				updateAdjust.setAdjustAcctStatus(AdjustAcctStatusEnum.CLOSED.getCode());
				updateAdjust.setUpdatedTime(LocalDateTime.now());
				boolean flag = orderLogAdjustService.updateById(updateAdjust);
				if (!flag){
					return R.failed("关闭营销调整流水号："+logAdjust.getAdjustId()+"时失败！");
				}
			}
		}
		return R.ok();
	}
}
