package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zyf
 * @program: woopay
 * @description: 还款订单预创建-子订单信息
 * @date 2021-12-02 18:37
 */
@Data
@ApiModel(value = "还款订单预创建-子订单信息")
public class SubRrecreateRepayOrderInfoDto {

	/**
	 * 外部子订单号
	 */
	@ApiModelProperty(value="外部子订单号")
	private String subOutOrdId;

	/**
	 * 资方编号
	 */
	@ApiModelProperty(value="资方编号")
	private String funderId;

	/**
	 * 订单金额
	 */
	@ApiModelProperty(value="订单金额")
	private BigDecimal amt;

	/**
	 * 商品描述
	 */
	@ApiModelProperty(value="商品描述")
	private String description;

	/**
	 * 还款原订单号
	 */
	@ApiModelProperty(value="还款原订单号")
	private String oriOrderId;

	/**
	 * 借据号
	 */
	@ApiModelProperty(value="借据号")
	private String iouId;

	/**
	 * 还款计划编号
	 */
	@ApiModelProperty(value="还款计划编号")
	private String repayPlanId;


}
