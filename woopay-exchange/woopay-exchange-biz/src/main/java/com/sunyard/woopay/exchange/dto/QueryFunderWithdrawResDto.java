package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.0
 * @Description 充值/体现查询
 * @Author: lvzhen
 * @Date: 2022/7/27 9:59
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "充值/体现查询")
public class QueryFunderWithdrawResDto {

	private String result;

	private String resultMsg;

	@ApiModelProperty(value = "外部充值/提现订单号")
	private String outOrderId;
	@ApiModelProperty(value = "充值/提现订单号")
	private String orderId;
	@ApiModelProperty(value = "金额")
	private String amount;
	@ApiModelProperty(value = "通知类型")
	private String notifyType;
	@ApiModelProperty(value = "状态")
	private String status;
	@ApiModelProperty(value = "创建时间")
	private String createdTime;
	@ApiModelProperty(value = "完成时间")
	private String compTime;
	@ApiModelProperty(value = "结果描述")
	private String respMsg;

}
