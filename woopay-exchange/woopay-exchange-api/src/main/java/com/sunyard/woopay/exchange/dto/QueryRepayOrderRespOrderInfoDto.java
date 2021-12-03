package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zyf
 * @program: woopay
 * @description: 还款订单查询-订单信息
 * @date 2021-12-02 19：29
 */
@Data
@ApiModel(value = "订单信息")
public class QueryRepayOrderRespOrderInfoDto {

	/**
	 * 订单标题
	 */
	@ApiModelProperty(value="订单标题")
	private String subject;

	/**
	 * 订单总金额
	 */
	@ApiModelProperty(value="订单总金额")
	private BigDecimal sumAmt;

	/**
	 * 子订单条数
	 */
	@ApiModelProperty(value="子订单条数")
	private int num;

	/**
	 * 订单创建时间
	 */
	@ApiModelProperty(value="订单创建时间")
	private String createdTime;

	/**
	 * 订单状态
	 */
	@ApiModelProperty(value="订单状态")
	private String orderStatus;

	/**
	 * 子订单列表
	 */
	@ApiModelProperty(value="子订单列表")
	private List<SubQueryRepayOrderInfoDto> subOrderList;


}
