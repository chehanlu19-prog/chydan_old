package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:分控准入总流程入参
 * @Auther: li.xiang
 * @create: 2022/1/14
 */
@Data
@ApiModel
public class RiskSpendReqDto {

	@ApiModelProperty(value="订单号")
	private String orderId;

	@ApiModelProperty(value="支付场景")
	private String bizScenes;

	@ApiModelProperty(value="是否分期")
	private String canStage;

	@ApiModelProperty(value="贷款金额")
	private String loanAmount;

	@ApiModelProperty(value="授信金额")
	private String defaultQuota;

	@ApiModelProperty(value="客户编号")
	private String customerId;

	@ApiModelProperty(value="客户姓名")
	private String customerName;

	@ApiModelProperty(value="证件类型")
	private String idType;

	@ApiModelProperty(value="证件号码")
	private String idNo;

	@ApiModelProperty(value="手机号码")
	private String phoneNumber;

	@ApiModelProperty(value="ip及设备信息")
	private String otherInfo;


}
