package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 客户信息
 * @Author : zyf
 * @Date : 2021/11/23 17:53
 * @Version : 1.0
 */
@Data
@ApiModel(value = "客户信息")
public class CustomerInfoDto {

	/**
	 * 客户编号
	 */
	@ApiModelProperty(value="客户编号")
	private String customerId;

	/**
	 * 客户名称
	 */
	@ApiModelProperty(value="客户名称")
	private String customerName;
}
