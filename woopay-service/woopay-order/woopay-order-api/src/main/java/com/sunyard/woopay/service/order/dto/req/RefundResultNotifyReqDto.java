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

	@ApiModelProperty("退款通道流水号")
	private String refundGalleryId;

	@ApiModelProperty("申请退款金额")
	private String applyAmt;

	@ApiModelProperty("订单状态")
	private String orderStatus;//3-已退款 4 退款失败

	@ApiModelProperty("退款时间")
	private String responseTime;

	@ApiModelProperty(value = "响应代码")
	private String responseCode;

	@ApiModelProperty(value = "响应消息")
	private String responseMessage;


}
