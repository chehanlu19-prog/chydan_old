package com.sunyard.woopay.exchange.dto.refund;

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * Description:退款订单查询（新商家）
 * User: li.xiang
 * Date:2022/10/27 10:29
 */
@Data
@ApiModel(value = "退款订单查询（新商家）")
public class QueryRefundOrderMchRespDto {

	/**
     * 外部退款订单号
	 */
	private String outRefundOrderId;

	/**
	 *平台退款订单号
	 */
	private String refundOrderId;

	/**
	 *退款源订单号
	 */
	private String orderId;
	/**
	 *退款金额
	 */
	private String refundAmt;
	/**
	 *订单剩余可退金额
	 */
	private String surplusAmt;
	/**
	 *退款状态
	 */
	private String refundStatus;
	/**
	 *退款申请时间
	 */
	private String createdTime;
	/**
	 *退款完成时间
	 */
	private String refundTime;

}
