package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 订单基本信息类
 * @date 2021-03-02 15:15:27
 */
@Data
@ApiModel(value = "订单基本信息")
public class OrderInfoDto {

	/**
	 * 订单标题
	 */
	@ApiModelProperty(value="订单标题")
	private String subject;

	/**
	 * 订单总金额
	 */
	@ApiModelProperty(value="订单总金额")
	private BigDecimal totalAmt;

	/**
	 * 交易状态
	 */
	@ApiModelProperty(value="交易状态")
	private String txnStatus;

	/**
	 * 已退款次数
	 */
	@ApiModelProperty(value="已退款次数")
	private int refCnt;

	/**
	 * 已退款金额
	 */
	@ApiModelProperty(value="已退款金额")
	private BigDecimal refAmt;

	/**
	 * 子订单信息数组
	 */
	@ApiModelProperty(value="子订单信息数组")
	private List<SubOrder> subOrders;


}
