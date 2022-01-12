package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 还款订单流水dto
 * @author li.xiang
 * @date 2021-12-3 17:12:56
 */
@Data
@ApiModel(value = "还款订单流水表")
public class RePayOrderQueryInfoRespDto {
	/**
	 * 外部订单编号
	 */
	@ApiModelProperty(value="外部订单编号")
	private String outOrderId;
	/**
	 * 订单编号
	 */
	@ApiModelProperty(value="平台订单编号")
	private String orderId;
	/**
	 * 业务渠道
	 */
	@ApiModelProperty(value="业务渠道")
	private String bizChannel;
	/**
	 * 请求时间
	 */
	@ApiModelProperty(value="请求时间")
	private String requestTime;
	/**
	 * 订单标题
	 */
	@ApiModelProperty(value="订单标题")
	private String subject;
	/**
	 * 订单总金额
	 */
	@ApiModelProperty(value="订单总金额")
	private BigDecimal orderSumAmt;
	/**
	 * 订单应付金额
	 */
	@ApiModelProperty(value="订单应付金额")
	private BigDecimal orderPayAmt;
	/**
	 * 订单实付金额
	 */
	@ApiModelProperty(value="订单实付金额")
	private BigDecimal payAmt;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间")
	private String createdTime;
	/**
	 * 营销金额
	 */
	@ApiModelProperty(value = "营销金额")
	private BigDecimal orderPayAjustAmt;
	/**
	 * 订单状态
	 */
	@ApiModelProperty(value = "订单状态")
	private String orderStatus;
	/**
	 * 子订单条数
	 */
	@ApiModelProperty(value = "子订单条数")
	private String subOrderSize;

}

