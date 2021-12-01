package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description:创建订单调整表dto
 * @Auther: li.xiang
 * @create: 2021/11/30
 */
@Data
@ApiModel(value = "创建订单调整表dto")
public class AdjustCreateRespDto {

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty("订单应付金额")
	private BigDecimal orderPayAmt;
}
