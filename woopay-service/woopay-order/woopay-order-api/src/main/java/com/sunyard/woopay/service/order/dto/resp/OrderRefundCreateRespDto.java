package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 退款订单返回实体类
 * @author: ali.lv
 * @create: 2021/11/30 2:02 下午
 **/
@Data
@ApiModel(value = "订单退款")
public class OrderRefundCreateRespDto {

	@ApiModelProperty("外部退款订单号")
	private String outRfndOrdId;

	@ApiModelProperty("退款订单号")
	private String rfndOrdId;

	@ApiModelProperty("退款金额")
	private String rfndAmt;

	@ApiModelProperty("订单状态")
	private String orderStatus;//00-已受理 01-退款中 02-已退款
}
