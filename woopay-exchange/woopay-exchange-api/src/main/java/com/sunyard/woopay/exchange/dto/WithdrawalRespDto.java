package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author wd
 * @program: woopay
 * @description: 提现接口相应业务参数
 * @date 2021-05-06 10:36:38
 * @Version 1.0
 */
@Data
@ApiModel(value = "提现接口响应业务参数")
public class WithdrawalRespDto {

	/**
	 * 业务系统请求订单号
	 */
	@ApiModelProperty(value="业务系统请求订单号")
	private String reqWithdrawalsId;

	/**
	 * 平台记账订单号
	 */
	@ApiModelProperty(value="平台记账订单号")
	private String withdrawalsId;

	/**
	 * 提现金额
	 */
	@ApiModelProperty(value="提现金额")
	private BigDecimal amount;

	/**
	 * 交易状态
	 */
	@ApiModelProperty(value="交易状态")
	private String status;
}
