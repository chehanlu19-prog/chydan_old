package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/11/29
 */
@Data
@ApiModel
public class PayResultnNotifyReqDto implements BaseReqContentDto {

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty("通道支付流水号")
	private String galleryPayNo;

	@ApiModelProperty("支付订单状态 3 支付成功 4支付失败 ")
	private String orderStatus;

	@ApiModelProperty("实付金额")
	private BigDecimal payAmt;

	@ApiModelProperty("通道手续费")
	private BigDecimal galleryFeeAmt;

	@ApiModelProperty("响应码")
	private String respCode;

	@ApiModelProperty("响应消息")
	private String respMsg;

	@ApiModelProperty(value = "支付成功时间")
	private String responseTime;

	@Override
	public void validateParam() {
		OrderException.isEmpty("通道支付流水号",galleryPayNo);
		OrderException.isEmpty("支付订单状态",orderStatus);
	}
}
