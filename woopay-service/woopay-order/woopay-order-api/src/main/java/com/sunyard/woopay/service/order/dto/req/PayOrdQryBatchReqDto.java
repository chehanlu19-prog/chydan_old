package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/8
 */
@Data
@ApiModel
public class PayOrdQryBatchReqDto {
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
	/**
	 * 父订单编号
	 */
	@ApiModelProperty(value="父订单编号")
	private String prntOrderId;
}
