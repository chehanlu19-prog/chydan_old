package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description 合并支付订单信息
 * @Author : diao.w
 * @Date : 2021/1/19 1* @Version : 1.0
 */
@Data
@ApiModel(value = "合单支付订单信息")
public class MergeOrderInfoDto  {

	/**
	 * 订单标题
	 */
	@ApiModelProperty(value="订单标题")
	private String subject;

	/**
	 * 描述
	 */
	@ApiModelProperty(value="描述")
	private String description;

	/**
	 * 订单总金额
	 */
	@ApiModelProperty(value="订单总金额")
	private BigDecimal totalAmt;

	/**
	 * 合单支付商户订单信息数组
	 */
	@ApiModelProperty(value="合单支付商户订单信息数组")
	private List<SubOrderInfoDto> subOrders;

}
