package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:退款结果通知
 * @author: ali.lv
 * @create: 2021/11/30 7:32 下午
 **/
@Data
@ApiModel(value = "退款结果通知")
public class RefundResultNotifyRespDto {

	@ApiModelProperty("子退款单号")
	private String subRfndOrdId;

	@ApiModelProperty("原支付单订单号")
	private String orderId;

	@ApiModelProperty("原订单支付金额")
	private String orderPayAmt;

	@ApiModelProperty("实际退款金额")
	private String refundedAmt;

	@ApiModelProperty("退款状态")
	private String refundStatus;

	@ApiModelProperty("finishedTime")
	private String finishedTime;
}
