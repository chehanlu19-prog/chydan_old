package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zyf
 * @program: woopay
 * @description: 退款订单查询-订单信息
 * @date 2021-11-22 11:09:01
 */
@Data
@ApiModel(value = "订单信息")
public class QueryRefundOrderDetailInfoDto {

	/**
	 * 子退款单号
	 */
	@ApiModelProperty(value="子退款单号")
	private String subRfndOrdId;

	/**
	 * 原支付单订单号
	 */
	@ApiModelProperty(value="原支付单订单号")
	private BigDecimal orderId;

	/**
	 * 原订单支付金额
	 */
	@ApiModelProperty(value="原订单支付金额")
	private BigDecimal orderPayAmt;

	/**
	 * 实际退款金额
	 */
	@ApiModelProperty(value="实际退款金额")
	private String refundedAmt;

	/**
	 * 退款状态
	 */
	@ApiModelProperty(value="退款状态")
	private String refundStatus;

	/**
	 * 退款完成时间
	 */
	@ApiModelProperty(value="退款完成时间")
	private String finishedTime;
}
