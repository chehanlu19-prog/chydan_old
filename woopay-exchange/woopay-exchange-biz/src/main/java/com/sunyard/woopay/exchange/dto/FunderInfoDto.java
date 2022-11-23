package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;


/**
 * @Description 资方信息
 * @Author : zyf
 * @Date : 2021/11/25 14:08
 * @Version : 1.0
 */
@Data
@ApiModel(value = "资方信息")
public class FunderInfoDto {

	/**
	 * 资方编号
	 */
	@ApiModelProperty(value="资方编号")
	private String funderId;

	/**
	 * 资方收款金额
	 */
	@ApiModelProperty(value="资方收款金额")
	private BigDecimal funderPayAmount;

	/**
	 * 外部用户ID
	 */
	@ApiModelProperty(value="外部用户ID")
	private String outUserId;


}
