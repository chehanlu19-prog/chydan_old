package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @description: 退款订单返回实体类
 * @author: ali.lv
 * @create: 2021/11/30 2:02 下午
 **/
@Data
@ApiModel(value = "订单退款列表")
public class InvokeRefundRespDto {

	@ApiModelProperty("退款订单号")
	private String refundId;

	@ApiModelProperty("原支付订单号")
	private String orderId;

	@ApiModelProperty("外部退款订单号")
	private String outRefundId;

	@ApiModelProperty("退款状态")
	private String refundStatus;

	@ApiModelProperty("订单应退金额")
	private BigDecimal orderShRefundAmt;

}
