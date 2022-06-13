package com.sunyard.woopay.service.order.dto.req.order;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lz
 * @Description:订单与用户关联
 * @create: 2022/06/13
 */
@Data
@ApiModel
public class OrderLinkCustomerReqDto {

	@ApiModelProperty("外部订单号")
	private String outOrderId;

	@ApiModelProperty("用户号")
	private String customerId;

}
