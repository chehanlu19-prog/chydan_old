package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 主订单状态查询响应参数
 * @date 2021-06-09 11:14:18
 * @Version 1.0
 */
@Data
@ApiModel(value = "主订单状态查询响应参数")
public class OrdStatusRespDto {

	@ApiModelProperty(value="系统编号")
	private String bizSysId;

	@ApiModelProperty(value="支付订单号")
	private String payOrdId;

	@ApiModelProperty(value="订单支付状态")
	private String txnStatus;

	@ApiModelProperty(value="返回地址")
	private String returnUrl;

	@ApiModelProperty(value="订单标题")
	private String subject;

	@ApiModelProperty(value="订单金额")
	private String orderAmt;



}
