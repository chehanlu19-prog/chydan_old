package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.csp.sentinel.util.StringUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustRefundNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.credit.dto.req.RefundReqDto;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.channel.dto.notify.RefundNotifyDto;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.order.dto.req.NotifyMchRefundReqDto;
import com.sunyard.woopay.service.order.dto.req.OrderRefundQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.RefundResultNotifyReqDto;
import com.sunyard.woopay.service.order.dto.resp.OrderRefundQueryRespDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.sendMerchant.FunderRequest;
import com.sunyard.woopay.service.order.sendMerchant.config.FunderConfig;
import com.sunyard.woopay.service.order.sendMerchant.util.DateUtil;
import com.sunyard.woopay.service.order.service.NotifyService;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * @Description:退款结果通知类服务
 * @Auther: li.xiang
 * @create: 2021/12/11
 */
@Slf4j
@Service
@AllArgsConstructor
public class RefundNotifyManager {

	@Autowired
	@Qualifier
	private Map<String, NotifyService> notifyServiceMap;

	@Autowired
	private IntoFeign intoFeign;

	@Autowired
	private NotifyMerchant notifyMerchant;

	@Autowired
	private RefundManage refundManage;

	@Autowired
	private DataboardManager databoardManager;

	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

	private final FunderConfig funderConfig;
	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogGalleryService orderLogGalleryService;

	/**
	 * 退款结果通知
	 * 1.入参校验
	 * 2.更新退款订单流水表和退款支付通道流水表的订单状态
	 * 3.如果退款成功，则调信贷中心，额度恢复
	 * @param reqDto
	 * @return
	 */
	public R refundResultNotify(RefundResultNotifyReqDto reqDto){
		try {
			log.info("收到退款结果通知入参：{}",reqDto);
			//查询通道流水号
			OrderLogGallery orderLogGallery=orderLogGalleryService.getById(reqDto.getRefundGalleryId());
			if(orderLogGallery==null){
				log.info("未查询到通道支付流水！");
				return R.failed("未查询到通道支付流水");
			}
			if(!GalleryOrderStatusEnum.PAYTING.getCode().equals(orderLogGallery.getTrxStatus())&&!GalleryOrderStatusEnum.WAIT_PAY.getCode().equals(orderLogGallery.getTrxStatus())){
				log.info("该退款通道流水已经交易完成");
				return R.ok("该退款通道流水已经交易完成");
			}
			//查询退款订单表
			OrderLogRefund orderLogRefund =orderLogRefundService.getById(orderLogGallery.getOrderId());
			if(orderLogRefund == null){
				return R.failed("未查到退款订单信息！");
			}
			if(!RefundStatusEnum.REFUNDING.getCode().equals(orderLogGallery.getTrxStatus())&&!RefundStatusEnum.WAIT_REFUND.getCode().equals(orderLogGallery.getTrxStatus())){
				log.info("该退款订单流水已经交易完成");
				return R.ok("该退款订单流水已经交易完成");
			}
			OrderLogPay orderLogPay = orderLogPayService.queryByOrderId(orderLogRefund.getRefundOriOrderId(),null);
			if(orderLogPay==null){
				log.info("未查询到原订单！");
				return R.failed("未查询到原订单");
			}
			//更新通道流水为支付成功、支付失败
			if (!updateGalleryStatus(orderLogGallery,reqDto)){
				return R.failed("更新通道订单流水失败！");
			}
			//更新退款订单状态，支付成功、支付失败
			if (!updateRefundStatus(orderLogRefund,reqDto)){
				return R.failed("更新退款订单流水号失败！");
			}

			log.info("根据订单编号的父订单编号查询所有子退款订单！");
			QueryWrapper fWrapper = new QueryWrapper();
			fWrapper.eq("prnt_refund_id",orderLogRefund.getPrntRefundId());
			List<OrderLogRefund> orderLogRefundList =orderLogRefundService.list(fWrapper);
			if(orderLogRefundList.isEmpty()){
				return R.failed("未查到父退款订单信息！");
			}
			boolean flag = reqDto.getOrderStatus().equals(RefundStatusEnum.REFUND_SUCCESS.getCode());
			log.info("判断退款是否成功标志：{}",flag);
			OrderLogRefund prntOrdRefund = new OrderLogRefund();
			if(flag){
				log.info("退还款单的时候，需要调信贷，客户退款通知");
				if(RefundTypeEnum.REFUND.getCode().equals(orderLogRefund.getRefundType())){
					log.info("更新还款订单表的状态为退款成功，退款原支付订单号：{}",prntOrdRefund.getRefundOriOrderId());
					orderLogPayService.updateOrderStatus(orderLogRefund.getRefundOriOrderId(), OrderStatusEnum.REFUND_SUCCESS.getCode(),OrderStatusEnum.REFUND_SUCCESS.getMsg());

					CustRefundNotifyReqDto refundNotifyReqDto = refundNotifyReqDto(orderLogRefund,orderLogGallery.getGalleryOrderId());
					log.info("调信贷客户退款通知服务入参：{}",refundNotifyReqDto);
					R refundNotify = intoFeign.custRefundNotify(refundNotifyReqDto, SecurityConstants.FROM_IN);
					log.info("调信贷客户退款通知服务入参：{}",refundNotifyReqDto);
					if(refundNotify.isFail()){
						log.error("更新还款订单表的状态为退款成功，退款原支付订单号：{}",prntOrdRefund.getRefundOriOrderId());
						//return R.failed(RespCode.FAIL.value(), "调信贷中心：【客户退款通知失败】");
					}
				}
			/*	if(RefundTypeEnum.REFUND.getCode().equals(orderLogRefund.getRefundType())){
					NotifyService notifyService = notifyServiceMap.get("cust");
					if(notifyService == null){
						throw new RuntimeException("不支持该交易类型");
					}
					notifyService.sendMessage(JSONUtil.toJsonStr(refundNotifyReqDto(orderLogRefund,orderLogGallery.getGalleryOrderId())));
				}*/
				//判断所有的退款单是否都退款完成
				boolean prntFlag = true;
				//还款订单信息
				for(OrderLogRefund orderLogRefund1:orderLogRefundList){
					if(!orderLogRefund1.getRefundId().equals(orderLogRefund1.getPrntRefundId())){
						if(!RefundStatusEnum.REFUND_SUCCESS.getCode().equals(orderLogRefund1.getRefundStatus())){
							prntFlag = false;
						}
					}else{
						prntOrdRefund = orderLogRefund1;
					}
				}
				log.info("判断所有退款是否成功标志：{}",prntFlag);
				if(prntFlag){
					OrderLogRefund prntUpdRefund = new OrderLogRefund();
					prntUpdRefund.setRefundId(orderLogRefund.getPrntRefundId());
					prntUpdRefund.setRefundStatus(RefundStatusEnum.REFUND_SUCCESS.getCode());
					prntUpdRefund.setRefundStatusDesc(RefundStatusEnum.REFUND_SUCCESS.getMsg());
					prntUpdRefund.setUpdatedTime(LocalDateTime.now());
					String refundTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmssSSS"));
					prntUpdRefund.setRefundTime(refundTime);
					boolean prntUpdFlag =orderLogRefundService.updateById(prntUpdRefund);
					if (!prntUpdFlag){
						return R.failed("更新父退款订单状态失败！");
					}
					log.info("更新主订单表的状态为退款成功，退款原支付订单号：{}",prntOrdRefund.getRefundOriOrderId());
					orderLogPayService.updateOrderStatus(prntOrdRefund.getRefundOriOrderId(), OrderStatusEnum.REFUND_SUCCESS.getCode(),OrderStatusEnum.REFUND_SUCCESS.getMsg());
					//通知商家退款结果
					R notifyMerResult = notifyMerchant(orderLogRefund);
					if(!notifyMerResult.isSuccess()){
						return notifyMerResult;
					}
					//退款成功通知信贷
					RefundReqDto refundReqDto = RefundReqDto.build(prntOrdRefund.getRefundOriOrderId());
					log.info("退款成功通知信贷服务入参：【{}】",refundReqDto);
					R result = intoFeign.refund(refundReqDto,SecurityConstants.FROM_IN);
					log.info("退款成功通知信贷服务出参：【{}】",result);
					if(!result.isSuccess()){
						throw new OrderException("退款成功通知信贷服务失败原因"+result.getMsg());
					}
					OrderLogPay creditOrdPay = new OrderLogPay();
					//更新订单表额度冻结状态 //00 额度冻结、01 取消冻结、02 额度扣除 03 恢复额度
					creditOrdPay.setQuotaUpdateStatus(QuotaChangeEnum.RECOVER.getCode());
					//更新订单表的额度变更状态
					creditOrdPay.setOrderId(orderLogPay.getOrderId());
					creditOrdPay.setUpdatedTime(LocalDateTime.now());
					log.info("更新支付订单流水表的额度恢复入参:{}",creditOrdPay);
					if(!orderLogPayService.updateById(creditOrdPay)){
						log.info("更新支付订单流水表的额度变更状态失败！");
					}
					//TODO 更新数据看板
					databoardManager.refundUpdate(orderLogRefund.getPrntRefundId());
				}

			/*	//退款成功通知信贷
				R result = intoFeign.refund(RefundReqDto.build(orderLogRefund.getRefundOriOrderId()),SecurityConstants.FROM_IN);
				if(result.isFail()){
					log.info("退款成功通知信贷服务失败原因：【{}】",result.getMsg());
					throw new OrderException("退款成功通知信贷服务失败原因"+result.getMsg());
				}
				OrderLogPay creditOrdPay = new OrderLogPay();
				//更新订单表额度冻结状态 //00 额度冻结、01 取消冻结、02 额度扣除 03 恢复额度
				creditOrdPay.setQuotaUpdateStatus(QuotaChangeEnum.RECOVER.getCode());
				//更新订单表的额度变更状态
				creditOrdPay.setOrderId(orderLogPay.getOrderId());
				creditOrdPay.setUpdatedTime(LocalDateTime.now());
				log.info("更新支付订单流水表的额度恢复入参:{}",creditOrdPay);
				if(!orderLogPayService.updateById(creditOrdPay)){
					log.info("更新支付订单流水表的额度变更状态失败！");
				}*/
			}
			//TODO 调营销系统 营销回退
			return R.ok();
		} catch (Exception e) {
			e.printStackTrace();
			return R.failed();
		}
	}
	/**
	 * 支付失败则调信贷中心解除冻结
	 * 支付成功则生成还款计划及借据，扣除额度
	 * @return
	 */
	public void creditQuotaRecover(OrderLogPay ordPay) {
		if(ordPay.getQuotaUpdateStatus().equals(QuotaChangeEnum.RECOVER.getCode())){
			log.info("已对该笔订单进行额度恢复，不再调信贷系统！");
			return;
		}
		QuotaChangeReqDto changeReqDto = new QuotaChangeReqDto();
		changeReqDto.setChangeAmout(ordPay.getFunderPayAmt());
		changeReqDto.setCustomerId(ordPay.getCustomerId());
		changeReqDto.setMerchantId(ordPay.getMerchantId());
		changeReqDto.setChangeType(QuotaChangeEnum.RECOVER.getCode());
		changeReqDto.setOrderId(ordPay.getOrderId());
		changeReqDto.setPayScenes(ordPay.getBizScenes());
		log.info("调信贷中心恢复额度入参:{}",changeReqDto);
		R result = intoFeign.quotaChange(changeReqDto, SecurityConstants.FROM_IN);
		if(result.isFail()){
			log.info("调信贷中心恢复额度服务失败原因：【{}】",result.getMsg());
			throw new OrderException("调信贷中心恢复额度服务失败原因"+result.getMsg());
		}
	}

	@RabbitListener(bindings = @QueueBinding(
			key = "${mq.config.refund_notify.queue.routeKey}",
			value = @Queue(value = "${mq.config.refund_notify.queue.name}", durable = "true"),
			exchange = @Exchange(name = "${mq.config.exchange.name}", type = "x-delayed-message", arguments = @Argument(name = "x-delayed-type", value = "direct"))))
	@RabbitHandler
	public void getRefundResultNotify(Message message,Channel channel) throws IOException {
		try {
			log.info("接收到退款结果通知消息:{}",new String(message.getBody()));
			MessageDto messageDto = JSONUtil.toBean(new String(message.getBody()),MessageDto.class);
			RefundNotifyDto refundNotifyDto =JSONUtil.toBean(messageDto.getMessageData(),RefundNotifyDto.class);

			RefundResultNotifyReqDto reqDto = new RefundResultNotifyReqDto();
			if(refundNotifyDto.getStatus().equals("20")){
				reqDto.setOrderStatus("3");
			}else if(refundNotifyDto.getStatus().equals("30") || refundNotifyDto.getStatus().equals("40")){
				reqDto.setOrderStatus("4");
			}else{
				return;
			}
			reqDto.setResponseMessage(refundNotifyDto.getResponseMessage());
			reqDto.setResponseCode(refundNotifyDto.getResponseCode());
			reqDto.setApplyAmt(refundNotifyDto.getAmount());
			reqDto.setRefundGalleryId(refundNotifyDto.getTxSN());
			reqDto.setResponseTime(refundNotifyDto.getResponseTime());
			refundResultNotify(reqDto);
			// 确认消息，从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
		} catch (Exception e) {
			//重新回到队列
			//requeue =true 重回队列，false 丢弃
			channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
		}
	}

	/**
	 * 更新退款订单状态
	 * @param orderLogRefund
	 * @param reqDto
	 * @return
	 */
	public boolean updateRefundStatus(OrderLogRefund orderLogRefund,RefundResultNotifyReqDto reqDto){
		OrderLogRefund orderLogFund1 = new OrderLogRefund();
		orderLogFund1.setRefundId(orderLogRefund.getRefundId());
		orderLogFund1.setRefundStatus(reqDto.getOrderStatus());
		orderLogFund1.setRefundStatusDesc(RefundStatusEnum.get(reqDto.getOrderStatus()).getMsg());
		if(!RefundStatusEnum.REFUND_SUCCESS.getCode().equals(reqDto.getOrderStatus())){
			orderLogFund1.setRefundStatus(RefundStatusEnum.REFUND_FAILD.getCode());
			orderLogFund1.setRefundStatusDesc(RefundStatusEnum.REFUND_FAILD.getMsg());
		}
		orderLogFund1.setRefundTime(reqDto.getResponseTime());
		orderLogFund1.setRespCode(reqDto.getResponseCode());
		orderLogFund1.setRespMsg(reqDto.getResponseMessage());
		orderLogFund1.setUpdatedTime(LocalDateTime.now());
		return orderLogRefundService.updateById(orderLogFund1);
	}

	/**
	 * 更新通道订单状态
	 * @param orderLogGallery
	 * @param reqDto
	 * @return
	 */
	public boolean updateGalleryStatus(OrderLogGallery orderLogGallery,RefundResultNotifyReqDto reqDto){
		OrderLogGallery orderLogGallery1 = new OrderLogGallery();
		orderLogGallery1.setGalleryOrderId(orderLogGallery.getGalleryOrderId());
		if(!OrderStatusEnum.PAY_SUCCESS.getCode().equals(reqDto.getOrderStatus())){
			orderLogGallery1.setTrxStatus("4");//3 已支付、4支付失败
		}else{
			orderLogGallery1.setTrxStatus(reqDto.getOrderStatus());//3 已支付、4支付失败
		}
		orderLogGallery1.setActualAmt(new BigDecimal(reqDto.getApplyAmt()));
		orderLogGallery1.setTrxPayTime(reqDto.getResponseTime());
		orderLogGallery1.setRespCode(reqDto.getResponseCode());
		orderLogGallery1.setRespMsg(reqDto.getResponseMessage());
		orderLogGallery1.setUpdatedTime(LocalDateTime.now());
		log.info("更新退款订单的通道流水状态入参：{}",orderLogGallery1);
		return orderLogGalleryService.updateById(orderLogGallery1);
	}

	/**
	 * 组装客户退款通知--信贷
	 * @return
	 */
	public CustRefundNotifyReqDto refundNotifyReqDto(OrderLogRefund orderLogRefund,String galleryOrderId){
		CustRefundNotifyReqDto refundNotifyReqDto = new CustRefundNotifyReqDto();
		refundNotifyReqDto.setGalleryOrderId(galleryOrderId);
		refundNotifyReqDto.setRefundOrderId(orderLogRefund.getRefundId());
		refundNotifyReqDto.setRepayOrderId(orderLogRefund.getRefundOriOrderId());
		return refundNotifyReqDto;
	}

	/**
	 * 退款成功通知商家
	 * @param orderLogRefund
	 * @return
	 * @throws UnsupportedEncodingException
	 */
	private R notifyMerchant(OrderLogRefund orderLogRefund) throws UnsupportedEncodingException {
		if(StringUtils.isEmpty(orderLogRefund.getNotifyUrl())){
			log.info("商家退款通知地址为空，不发送消息通知！");
			return R.ok();
		}
		//查询父退款订单信息
		OrderRefundQueryReqDto refundQueryReqDto = new OrderRefundQueryReqDto();
		refundQueryReqDto.setRefundId(orderLogRefund.getPrntRefundId());
		R result = refundManage.queryOrderRefund(refundQueryReqDto);
		if(!result.isSuccess()){
			return R.failed("查询父退款订单信息失败！");
		}
		OrderRefundQueryRespDto respDto = (OrderRefundQueryRespDto)result.getData();

		//通知商家退款成功
		NotifyMchRefundReqDto refundReqDto = new NotifyMchRefundReqDto();
		BeanUtils.copyProperties(respDto,refundReqDto);
		refundReqDto.setRfndOrdId(respDto.getRefundId());
		refundReqDto.setOutRfndOrdId(respDto.getOutRefundId());
		refundReqDto.setCustomerPayAmt(respDto.getOrderShRefundAmt().toString());
		refundReqDto.setCustomerRefundedAmt(respDto.getOrderShRefundAmt().toString());
		refundReqDto.setBillDate(respDto.getRefundTime().substring(0,8));
		if(respDto.getMchRefundAmt() != null){
			refundReqDto.setApplyAmt(respDto.getMchRefundAmt().toString());
			refundReqDto.setRefundedAmt(respDto.getMchRefundAmt().toString());
		}
		refundReqDto.setFinishedTime(respDto.getRefundTime());
		refundReqDto.setOrderStatus(respDto.getRefundStatus());
		log.info("通知商家退款结果入参：{}",refundReqDto);

		FunderRequest request = new FunderRequest();
		request.setVersion(funderConfig.getApiVersion());
		request.setSignType(funderConfig.getSignType());
		request.setReqDate(DateUtil.getDate());
		request.setReqTime(DateUtil.getTime());
		request.setSourceType(funderConfig.getSourceType());
		request.setSourceId(funderConfig.getSourceId());
		request.setTransCode(refundReqDto.getTxnCode());
		request.setBizContent(JSONUtil.toJsonStr(refundReqDto));
		//String plaintext = JSONUtil.toJsonStr(refundReqDto);
	/*	if (StringUtil.isEmpty(funderConfig.getEncryptType())) {
			request.setBizContent(plaintext);
		}else if (StringUtil.equalsIgnoreCase("base64", funderConfig.getEncryptType())) {
			request.setBizContent(Base64.getEncoder().encodeToString(plaintext.getBytes("UTF-8")));
		}*/
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		messageNotifyRequestDto.setEventId("EventId_00003");
		EventParam eventParam = new EventParam();
		eventParam.setAddress(orderLogRefund.getNotifyUrl());
		messageNotifyRequestDto.setEventParam(eventParam);
		messageNotifyRequestDto.setEventContent(JSONUtil.toJsonStr(request));
		// 组装请求
		R resultMess = messageNotifyFeign.sendNotify(messageNotifyRequestDto,SecurityConstants.FROM_IN);
		log.info("通知消息中心【商户退款结果】结果：{}",resultMess);

		return R.ok();
	}
}
