package com.sunyard.woopay.service.order.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.GalleryOrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.QuotaChangeEnum;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustBorrowCancelReqDto;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.service.channel.dto.request.OrderColseDto;
import com.sunyard.woopay.service.channel.dto.response.OrderColseResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.manager.PayNotifyManager;
import com.sunyard.woopay.service.order.manager.SendMessage;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description:订单关闭服务
 * @Auther: guangw.dang
 * @create: 2021/12/19
 */
@Slf4j
@Service
@AllArgsConstructor
public class OrderCloseSchedule {

	private final OrderLogPayService orderLogPayService;
	private final OrderLogGalleryService orderLogGalleryService;

	@Autowired
	private PayNotifyManager payNotifyManager;

	@Autowired
	private IntoFeign intoFeign;

	@Autowired
	private CpcnServiceFeign cpcnServiceFeign;

	@Autowired
	private SendMessage sendMessage;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	/**
	 * 订单关闭服务
	 * @return
	 */
	@XxlJob("orderCloseHandler")
	public void orderClose() {
		log.info("订单关闭服务开始！");
		//查询支付订单流水表 条件：支付状态：待支付，支付中，订单超时时间大于等于当前时间
		List<OrderLogPay> orderList = orderLogPayService.queryTimeOutOrderClose();
		if(orderList.isEmpty()){
			log.info("未查询到需要关闭的的订单列表！");
			return;
		}
		//执行订单关闭事务
		for(OrderLogPay orderLogPay :orderList){
			try {
				if(BizTypeEnum.REPAY.getCode().equals(orderLogPay.getBizType())){
					//还款订单关闭
					repayOrderClose(orderLogPay);
				}else{
					//支付订单关闭
					payOrderClose(orderLogPay);
				}
			}catch (Exception e){
				log.error("当前订单号【{}】关闭失败",orderLogPay.getOrderId(),e);
				sendMessage.sendSysExceToMessage("订单关闭处理异常",orderLogPay.getOrderId(),BizTypeEnum.get(orderLogPay.getBizType()).getMsg(),e.getMessage());
			}
		}
		log.info("订单关闭服务结束！");
	}

	/**
	 * 支付订单关闭
	 * @param orderLogPay
	 */
	@Klock(keys = {"#orderLogPay.orderId"})
	public void payOrderClose(OrderLogPay orderLogPay){
		//支付中
		if(OrderStatusEnum.PAYING.getCode().equals(orderLogPay.getOrderStatus())){
			//中金关单
			galleryOrderColse(orderLogPay);
		}
		OrderLogPay ordPay = new OrderLogPay();
		//分期付订单
		if(BizTypeEnum.STAGE.getCode().equals(orderLogPay.getBizType())){
			if(OrderStatusEnum.PAYING.getCode().equals(orderLogPay.getOrderStatus())){
				//额度恢复
				payNotifyManager.creditQuotaChange(orderLogPay);
				ordPay.setQuotaUpdateStatus("01");
				//发借款申请取消通知
				CustBorrowCancelReqDto custBorrowCancelReqDto = new CustBorrowCancelReqDto();
				custBorrowCancelReqDto.setOrderId(orderLogPay.getOrderId());
				log.info("借款申请取消入参：{}",custBorrowCancelReqDto);
				R r1 = intoFeign.borrowCancel(custBorrowCancelReqDto, SecurityConstants.FROM_IN);
				if(r1.isFail()){
					log.error("订单【"+orderLogPay.getOrderId()+"】关闭时，借款申请取消通知发送失败！");
					sendMessage.sendSysExceToMessage("订单关闭处理异常",orderLogPay.getOrderId(),"支付","借款申请取消通知发送失败："+r1.getMsg());
				}
			}else if(OrderStatusEnum.WAIT_PAY.getCode().equals(orderLogPay.getOrderStatus())){
				//额度恢复
				if(QuotaChangeEnum.FREEZE.getCode().equals(orderLogPay.getQuotaUpdateStatus())){
					payNotifyManager.creditQuotaChange(orderLogPay);
					ordPay.setQuotaUpdateStatus("01");
				}
				//发借款申请取消通知
				if("01".equals(orderLogPay.getRiskSpendStatus())){
					CustBorrowCancelReqDto custBorrowCancelReqDto = new CustBorrowCancelReqDto();
					custBorrowCancelReqDto.setOrderId(orderLogPay.getOrderId());
					log.info("借款申请取消入参：{}",custBorrowCancelReqDto);
					R r1 = intoFeign.borrowCancel(custBorrowCancelReqDto, SecurityConstants.FROM_IN);
					if(r1.isFail()){
						log.error("订单【"+orderLogPay.getOrderId()+"】关闭时，借款申请取消通知发送失败！");
						sendMessage.sendSysExceToMessage("订单关闭处理异常",orderLogPay.getOrderId(),"支付","借款申请取消通知发送失败："+r1.getMsg());
					}
				}
			}
		}
		//营销关闭
		payNotifyManager.updateAdjustOrder(orderLogPay);
		//更新订单表的额度变更状态为：取消冻结，订单状态：订单关闭
		ordPay.setOrderId(orderLogPay.getOrderId());
		ordPay.setOrderStatus(OrderStatusEnum.PAY_CANCEL.getCode());
		ordPay.setOrderStatusDesc(OrderStatusEnum.PAY_CANCEL.getMsg());
		ordPay.setUpdatedTime(LocalDateTime.now());
		//log.info("更新支付订单流水表的支付状态入参:{}",ordPay);
		if(!orderLogPayService.updateById(ordPay)){
			log.error("更新订单【"+ordPay.getOrderId()+"】状态为:订单关闭时失败！");
			sendMessage.sendSysExceToMessage("订单关闭处理异常",orderLogPay.getOrderId(),"支付","更新订单状态失败！");
		}
	}
	/**
	 * 还款订单关闭
	 * @param orderLogPay
	 */
	@Klock(keys = {"#orderLogPay.orderId"})
	public void repayOrderClose(OrderLogPay orderLogPay){
		//支付中 中金关单
		if(OrderStatusEnum.PAYING.getCode().equals(orderLogPay.getOrderStatus())){
			galleryOrderColse(orderLogPay);
		}
		OrderLogPay updOrderPay = new OrderLogPay();
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("prnt_order_id",orderLogPay.getOrderId());
		List<OrderLogPay> list = orderLogPayService.list(wrapper);
		//关闭还款订单营销
		for(OrderLogPay ord : list){
			if(!ord.getOrderId().equals(ord.getPrntOrderId())){
				payNotifyManager.updateAdjustOrder(ord);
			}
		}
		//更新还款子单，还款父单的状态：已关闭
		updOrderPay.setOrderStatus(OrderStatusEnum.PAY_CANCEL.getCode());
		updOrderPay.setOrderStatusDesc(OrderStatusEnum.PAY_CANCEL.getMsg());
		updOrderPay.setPrntOrderId(orderLogPay.getOrderId());
		updOrderPay.setUpdatedTime(LocalDateTime.now());
		if(!orderLogPayService.update(updOrderPay,wrapper)){
			log.error("更新订单【"+orderLogPay.getOrderId()+"】状态为:订单关闭时失败！");
			sendMessage.sendSysExceToMessage("订单关闭处理异常",orderLogPay.getOrderId(),BizTypeEnum.REPAY.getMsg(),"更新订单状态失败！");
		}
	}

	/**
	 * 通道流水关闭
	 * @param orderLogPay
	 */
	private void galleryOrderColse(OrderLogPay orderLogPay) {
		OrderLogGallery logGallery = new OrderLogGallery();
		//中金通道关单
		OrderColseResDto orderColseResDto = ciccOrderClose(orderLogPay);
		logGallery.setRespCode(orderColseResDto.getResponseCode());
		logGallery.setRespMsg(orderColseResDto.getResponseMessage());
		//更新通道流水表状态为支付失败
		logGallery.setTrxStatus(GalleryOrderStatusEnum.PAY_CLOSE.getCode());
		logGallery.setUpdatedTime(LocalDateTime.now());
		QueryWrapper queryWrapper1 = new QueryWrapper();
		queryWrapper1.eq("order_id",orderLogPay.getOrderId());
		if(!orderLogGalleryService.update(logGallery,queryWrapper1)){
			log.error("更新通道流水【{}】状态为:流水关闭时失败！",orderLogPay.getOrderId());
			sendMessage.sendSysExceToMessage("订单关闭处理异常",orderLogPay.getOrderId(),BizTypeEnum.get(orderLogPay.getBizType()).getMsg(),"更新通道流水状态失败！");
		}

	}

	/**
	 * 中金关单
	 * @param orderLogPay
	 * @return
	 */
	public OrderColseResDto ciccOrderClose(OrderLogPay orderLogPay){
		//查询通道流水信息-查询原通道流水号
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("order_id",orderLogPay.getOrderId());
		queryWrapper.eq("trx_status","2");
		OrderLogGallery orderLogGallery = orderLogGalleryService.getOne(queryWrapper);
		if(orderLogGallery ==null){
			log.error("订单号[{}]无支付中的通道流水，无法进行关单操作！",orderLogPay.getOrderId());
			throw new OrderPayDealException("ORDER_CLOSE_ERROR","订单号【"+orderLogPay.getOrderId()+"】无支付中的通道流水，无法进行关单操作！");
		}
		//调用中金订单关闭
		OrderColseDto orderColseDto = new OrderColseDto();
		orderColseDto.setCloseType("10");//10 关单
		orderColseDto.setPaymentTxSN(orderLogGallery.getGalleryOrderId());
		orderColseDto.setTxSN(sequence.nextNo());
		log.info("订单关闭入参：【{}】", orderColseDto);
		R r = cpcnServiceFeign.orderColse(orderColseDto, SecurityConstants.FROM_IN);
		log.info("订单关闭出参：{}",r);
		if(r.isFail() || r.getData()==null){
			throw new OrderPayDealException("ORDER_CLOSE_ERROR",r.getMsg());
		}
		OrderColseResDto orderColseResDto = ConvertUtils.convertData(r.getData(),OrderColseResDto.class);
		if(orderColseResDto.getStatus().equals("20")){//关单状态，10=关单成功，20=关单失败
			throw new OrderPayDealException(orderColseResDto.getResponseCode(),orderColseResDto.getResponseMessage());
		}
		return orderColseResDto;
	}
}
