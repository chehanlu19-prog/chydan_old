package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:查询订单信息DTO
 * @Auther: li.xiang
 * @create: 2021/11/29
 */
@Data
@ApiModel
public class PayOrderQueryReqDto {
	/**
	 * 订单编号
	 */
	@ApiModelProperty(value="订单编号")
	private String orderId;
	/**
	 * 外部订单编号
	 */
	@ApiModelProperty(value="外部订单编号")
	private String outOrderId;

}
