package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustRefundNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.channel.dto.notify.RefundNotifyDto;
import com.sunyard.woopay.service.order.dto.req.NotifyMchRefundReqDto;
import com.sunyard.woopay.service.order.dto.req.OrderRefundQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.RefundResultNotifyReqDto;
import com.sunyard.woopay.service.order.dto.resp.OrderRefundQueryRespDto;
import com.sunyard.woopay.service.order.exception.OrderException;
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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
			log.info("更新退款通道流水状态！");
			boolean galleryFlag = updateGalleryStatus(orderLogGallery,reqDto);
			log.info("更新退款订单的通道流水状态结果：{}",galleryFlag);
			if (!galleryFlag){
				return R.failed("更新通道订单流水失败！");
			}
			//更新退款订单状态，支付成功、支付失败
			log.info("更新退款订单流水状态！");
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
			log.info("判断退款是否成功标志：",flag);
			if(flag){
				boolean prntFlag = true;
				for(OrderLogRefund orderLogRefund1:orderLogRefundList){
					if(!orderLogRefund1.getRefundId().equals(orderLogRefund1.getPrntRefundId())){
						if(!RefundStatusEnum.REFUND_SUCCESS.getCode().equals(orderLogRefund1.getRefundStatus())){
							prntFlag = false;
						}
					}
				}
				if(prntFlag){
					//orderLogRefundService.updateRefundStatus(orderLogRefund.getPrntRefundId(),RefundStatusEnum.REFUND_SUCCESS.getCode(),null,null,null);
					OrderLogRefund prntUpdRefund = new OrderLogRefund();
					prntUpdRefund.setRefundId(orderLogRefund.getPrntRefundId());
					prntUpdRefund.setRefundStatus(RefundStatusEnum.REFUND_SUCCESS.getCode());
					prntUpdRefund.setUpdatedTime(LocalDateTime.now());
					String refundTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmssSSS"));
					prntUpdRefund.setRefundTime(refundTime);
					boolean prntUpdFlag =orderLogRefundService.updateById(prntUpdRefund);
					if (!prntUpdFlag){
						return R.failed("更新父退款订单状态失败！");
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
					R notifyResult = notifyMerchant.notifyMerchantRefund(refundReqDto);
					log.info("通知商家退款结果出参：{}",notifyResult);
				}
				//更新主订单表的状态为-退款成功
				log.info("更新主订单表的状态为-退款成功");
				orderLogPayService.updateOrderStatus(orderLogRefund.getRefundOriOrderId(), OrderStatusEnum.REFUND_SUCCESS.getCode(),reqDto.getResponseMessage());

				log.info("退还款单的时候，需要调信贷，客户退款通知");
				// todo 退还款时此处代码有问题，需修改
				if(orderLogRefund.getRefundType().equals("01")){
				/*	R refundNotify = intoFeign.custRefundNotify(refundNotifyReqDto(orderLogRefund,orderLogGallery.getOrderId()), SecurityConstants.FROM_IN);
					if(refundNotify.isFail()){
						return R.failed(RespCode.FAIL.value(), "调信贷中心：【客户退款通知失败】");
					}*/
					NotifyService notifyService = notifyServiceMap.get("cust");
					if(notifyService == null){
						throw new RuntimeException("不支持该交易类型");
					}
					notifyService.sendMessage(JSONUtil.toJsonStr(refundNotifyReqDto(orderLogRefund,orderLogGallery.getOrderId())));
				}else if(orderLogRefund.getRefundType().equals("00")
						&& BizTypeEnum.STAGE.getCode().equals(orderLogPay.getBizType())){
					//TODO 根据退款父订单号、退款状态（退分期）查询是否存在还款单，若不存在还款单则恢复额度
					QueryWrapper orderQuery = new QueryWrapper();
					orderQuery.eq("prnt_refund_id",orderLogRefund.getPrntRefundId());
					orderQuery.eq("refund_type","01");
					List<OrderLogPay> logPay = orderLogPayService.list(orderQuery);
					if(logPay.size()<=0){
						//调信贷中心 恢复额度
						creditQuotaRecover(orderLogPay);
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
						//调信贷中心更新还款计划状态为已退款
						R result = intoFeign.UpdateRepayPlanWithoutRepay(orderLogRefund.getRefundOriOrderId());
						if(result.isFail()){
							log.info("调信贷中心更新还款计划状态为已退款服务失败原因：【{}】",result.getMsg());
							throw new OrderException("调信贷中心更新还款计划状态为已退款服务失败原因"+result.getMsg());
						}

					}
				}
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
	 * @param ordPay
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
		orderLogFund1.setRefundStatusDesc(reqDto.getResponseMessage());
		orderLogFund1.setRefundTime(reqDto.getResponseTime());
		orderLogFund1.setRespCode(reqDto.getResponseCode());
		orderLogFund1.setRespMsg(reqDto.getResponseMessage());
		orderLogFund1.setUpdatedTime(LocalDateTime.now());
		log.info("更新退款订单的状态orderLogFund1入参：{}",orderLogFund1);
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
		orderLogGallery1.setRespCode(reqDto.getResponseCode());
		orderLogGallery1.setRespMsg(reqDto.getResponseMessage());
		orderLogGallery1.setUpdatedTime(LocalDateTime.now());
		log.info("更新退款订单的通道流水状态入参：{}",orderLogGallery1);
		return orderLogGalleryService.updateById(orderLogGallery1);
	}

	/**
	 * 客户退款通知
	 * @return
	 */
	public CustRefundNotifyReqDto refundNotifyReqDto(OrderLogRefund orderLogRefund,String galleryOrderId){
		CustRefundNotifyReqDto refundNotifyReqDto = new CustRefundNotifyReqDto();
		refundNotifyReqDto.setGalleryOrderId(galleryOrderId);
		refundNotifyReqDto.setRefundOrderId(orderLogRefund.getRefundId());
		refundNotifyReqDto.setRepayOrderId(orderLogRefund.getRefundOriOrderId());
		return refundNotifyReqDto;
	}


}
