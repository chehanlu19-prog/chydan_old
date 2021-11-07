package com.sunyard.woopay.service.recon.service;

import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaEvent;

public interface PlatBoaAcctOrderService {

	/**
     * 处理平台对账订单数据(主流程)
	 * @param boaEvent
     * @param boaBillTask
	 */
	void handlerPlatOrder(BoaEvent boaEvent, BoaBillTask boaBillTask);

	/**
	 * 处理平台虚拟账记账订单对账数据
	 * @param boaEvent
	 * @param boaBillTask
	 */
	void handlerBoaAcctConsume(BoaEvent boaEvent, BoaBillTask boaBillTask);

	/**
	 * 处理平台虚拟账记账订单对账数据
	 * @param boaEvent
	 * @param boaBillTask
	 */
	void handlerBoaAcctRecharge(BoaEvent boaEvent, BoaBillTask boaBillTask);

	/**
	 * 处理平台虚拟账下账订单数据
	 * @param boaEvent
	 * @param boaBillTask
	 */
	void handlerBoaAcctRefundConsume(BoaEvent boaEvent, BoaBillTask boaBillTask);

	/**
	 * 处理平台虚拟账下账订单数据
	 * @param boaEvent
	 * @param boaBillTask
	 */
	void handlerBoaAcctRefundRecharge(BoaEvent boaEvent, BoaBillTask boaBillTask);
}
