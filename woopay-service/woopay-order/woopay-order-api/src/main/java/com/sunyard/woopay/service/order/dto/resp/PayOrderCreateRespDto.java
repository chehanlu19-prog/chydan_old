package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:支付订单创建DTO
 * @Auther: li.xiang
 * @create: 2021/11/28
 */
@Data
@ApiModel(value = "支付订单创建")
public class PayOrderCreateRespDto {
	@ApiModelProperty("订单号")
	private String orderId;

}
