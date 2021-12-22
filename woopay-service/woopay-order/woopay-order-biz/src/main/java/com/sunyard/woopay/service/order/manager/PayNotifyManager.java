package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.QuotaChangeEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.dto.req.PayResultnNotifyReqDto;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Description: 通知相关服务
 * @Auther: li.xiang
 * @create: 2021/12/1
 */
@Slf4j
@Service
@AllArgsConstructor
public class PayNotifyManager {

	@Autowired
	private IntoFeign intoFeign;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogGalleryService orderLogGalleryService;
	/**
	 * 支付结果通知
	 * 1.入参校验
	 * 2.更新支付订单流水表和订单支付通道流水表的订单状态
	 * 3.调消息中心，通知商户或者woopay支付结果
	 * 4.如果支付成功，则调信贷中心，额度冻结
	 * 5.如果支付失败，则调信贷中心，额度接除冻结
	 * 6.调营销系统，核销营销活动
	 * @param reqDto
	 * @return
	 */
	public R payResultnNotify(PayResultnNotifyReqDto reqDto) {
		try {
			log.info("入参校验");
			reqDto.validateParam();

			log.info("更新订单支付流水表，和订单支付通道流水表的订单状态，实付金额");
			R upResult =updataStatus(reqDto);
			if(upResult.isFail()){
				return upResult;
			}
			//
			log.info("支付失败则需解除额度冻结");
			OrderLogPay ordPay = (OrderLogPay)upResult.getData();
			if(!"3".equals(reqDto.getOrderStatus())){
				creditQuotaChange(ordPay);
			}
			Boolean successFlag = reqDto.getOrderStatus().equals(OrderStatusEnum.PAY_SUCCESS.getCode()) ? true:false;
			//todo 调消息中心，通知商户或者woopay支付结果

			return R.ok();
		} catch (Exception e) {
			log.error("支付结果通知失败！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 更新订单支付流水表和支付通道流水表为
	 * 并查询订单信息
	 * @param reqDto
	 * @return
	 */
	public R updataStatus(PayResultnNotifyReqDto reqDto) {
		OrderLogGallery orderLogGallery = new OrderLogGallery();
		if(!"3".equals(reqDto.getOrderStatus())){
			orderLogGallery.setTrxStatus("4");//3 已支付、4支付失败
		}else{
			orderLogGallery.setTrxStatus(reqDto.getOrderStatus());//3 已支付、4支付失败
		}
		orderLogGallery.setActualAmt(reqDto.getPayAmt());
		orderLogGallery.setGalleryOrderId(reqDto.getGalleryPayNo());
		orderLogGallery.setRespCode(reqDto.getRespCode());
		orderLogGallery.setRespMsg(reqDto.getRespMsg());
		log.info("更新支付通道流水表状态入参：{}",orderLogGallery);
		Boolean galleryFalg = orderLogGalleryService.updateByOrderInfo(orderLogGallery);
		if(!galleryFalg){
			return R.failed("更新支付通道流水表失败！");
		}

		OrderLogPay orderLogPay = new OrderLogPay();
		orderLogPay.setOrderId(reqDto.getOrderId());
		orderLogPay.setOrderStatus(reqDto.getOrderStatus());
		orderLogPay.setOrderStatusDesc(reqDto.getRespMsg());
		orderLogPay.setPayAmt(reqDto.getPayAmt());
		orderLogPay.setRespCode(reqDto.getRespCode());
		orderLogPay.setRespMsg(reqDto.getRespMsg());
		orderLogPay.setOrderPayTime(reqDto.getResponseTime());
		if(reqDto.getOrderStatus().equals("3")){
			orderLogPay.setTradingDate(reqDto.getResponseTime().substring(0,8));
			orderLogPay.setTradingTime(reqDto.getResponseTime().substring(8));
		}
		log.info("更新支付订单流水表的支付状态入参:{}",orderLogPay);
		Boolean falg = orderLogPayService.updateById(orderLogPay);
		if(!falg){
			return R.failed("更新订单支付流水表失败！");
		}
		log.info("通过id更新订单信息入参:{}",orderLogPay.getOrderId());
		OrderLogPay ordPay = orderLogPayService.getById(orderLogPay.getOrderId());
		if(ordPay == null){
			return R.failed("查询支付订单表失败！");
		}
		log.info("通过id更新订单信息出参:{}",ordPay);
		return R.ok(ordPay);
	}

	/**
	 * 调信贷中心解除冻结
	 * @param ordPay
	 * @return
	 */
	public void creditQuotaChange(OrderLogPay ordPay) {
		QuotaChangeReqDto changeReqDto = new QuotaChangeReqDto();
		changeReqDto.setChangeAmout(ordPay.getFunderPayAmt());
		changeReqDto.setCustomerId(ordPay.getCustomerId());
		changeReqDto.setMerchantId(ordPay.getMerchantId());
		changeReqDto.setChangeType(QuotaChangeEnum.DISMISS.getCode());
		log.info("调信贷中心扣除额度入参:{}",changeReqDto);
		R result = intoFeign.quotaChange(changeReqDto, SecurityConstants.FROM_IN);
		if(result.isFail()){
			log.info("调信贷中心扣除额度服务失败，失败原因：【{}】",result.getMsg());
		}
		//更新订单表的额度变更状态为：取消冻结
		OrderLogPay orderLogPay = new OrderLogPay();
		orderLogPay.setOrderId(ordPay.getOrderId());
		orderLogPay.setQuotaUpdateStatus("01");
		log.info("更新支付订单流水表的支付状态入参:{}",orderLogPay);
		orderLogPayService.updateById(orderLogPay);
	}



}
