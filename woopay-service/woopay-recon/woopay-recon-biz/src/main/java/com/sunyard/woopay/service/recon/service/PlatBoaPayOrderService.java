package com.sunyard.woopay.service.recon.service;

import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaEvent;

public interface PlatBoaPayOrderService {

	/**
	 * 处理平台对账订单数据(主流程)
	 * @param boaEvent
	 * @param boaBillTask
	 */
	void handlerPlatOrder(BoaEvent boaEvent, BoaBillTask boaBillTask);

	/**
	 * 处理平台支付订单对账数据
	 * @param boaEvent
	 * @param boaBillTask
	 */
	void handlerPlatPayOrder(BoaEvent boaEvent, BoaBillTask boaBillTask);

	/**
	 * 处理平台退款订单数据
	 * @param boaEvent
	 * @param boaBillTask
	 */
	void handlerPlatRefundOrder(BoaEvent boaEvent, BoaBillTask boaBillTask);
}
