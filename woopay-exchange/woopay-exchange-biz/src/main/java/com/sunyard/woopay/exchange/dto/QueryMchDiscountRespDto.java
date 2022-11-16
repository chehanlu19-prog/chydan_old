package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @description
 * @date 2022-11-16 17:40
 */
@Data
public class QueryMchDiscountRespDto {

	/**
	 * 订单id
	 */
	@ApiModelProperty(value = "订单id")
	private String orderId;

	/**
	 * 折扣金额
	 *
	 */
	@ApiModelProperty(value = "折扣金额")
	private String mchMktAmt;

	/**
	 * 折扣后的总金额
	 */
	@ApiModelProperty(value = "折扣后的总金额")
	private  String mchOrderAmt;
}

