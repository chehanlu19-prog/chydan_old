package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * @description: 订单退款
 * @author: ali.lv
 * @create: 2021/11/30 10:18 上午
 **/
@Slf4j
@Data
@ApiModel(value = "订单退款")
public class InvokeRefundReqDto implements BaseReqContentDto {

	@ApiModelProperty("原支付订单号")
	private String orderId;

	@ApiModelProperty("原外部支付订单号")
	private String outOrderId;

	@ApiModelProperty("外部退款订单号")
	private String outRefundId;

	@ApiModelProperty("退款来源")
	private String source;

	@ApiModelProperty("退款原因")
	private String reason;

	@Override
	public void validateParam() {
		OrderException.isEmpty("原支付订单号",orderId);
		OrderException.isEmpty("外部退款订单号",outRefundId);
	}
}
