package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:退款结果通知请求参数
 * @author: ali.lv
 * @create: 2021/11/30 7:29 下午
 **/
@Data
public class RefundResultNotifyReqDto {

	@ApiModelProperty("外部退款订单号")
	private String outRfndOrdId;

	@ApiModelProperty("平台退款订单号")
	private String refundId;

	@ApiModelProperty("退款通道流水号")
	private String refundGalleryId;

	@ApiModelProperty("申请退款金额")
	private String applyAmt;

	@ApiModelProperty("已完成退款金额")
	private String refundedAmt;

	@ApiModelProperty("订单状态")
	private String orderStatus;//00-已受理 01-退款中 02-已退款 03-部分退款

	@ApiModelProperty("退款时间")
	private String responseTime;

	@ApiModelProperty(value = "响应代码")
	private String responseCode;

	@ApiModelProperty(value = "响应消息")
	private String responseMessage;


}
