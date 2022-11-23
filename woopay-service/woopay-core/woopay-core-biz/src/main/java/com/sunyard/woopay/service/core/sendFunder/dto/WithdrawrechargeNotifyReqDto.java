package com.sunyard.woopay.service.core.sendFunder.dto;


import com.kuye.chydan.service.order.dto.common.ResultRespDto;
import com.sunyard.woopay.service.core.sendFunder.FunderRequestContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @version 1.0
 * @Description 充值/体现通知资方
 * @Author: lvzhen
 * @Date: 2022/7/27 9:59
 */
@Data
public class WithdrawrechargeNotifyReqDto implements FunderRequestContent {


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


	@Override
	public String getTxnCode() {
		return "4020";
	}

	@Override
	public String getUrl() {
		return "/funder/account/withdrawrecharge/notify";
	}

	@Override
	public Class<ResultRespDto> getResponseClass() {
		return ResultRespDto.class;
	}
}
