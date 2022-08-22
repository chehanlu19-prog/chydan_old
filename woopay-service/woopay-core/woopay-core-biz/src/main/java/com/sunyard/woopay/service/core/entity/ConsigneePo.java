package com.sunyard.woopay.service.core.entity;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "经办人信息")
public class ConsigneePo {

	@ApiModelProperty(value = "经办人姓名")
	private String consigneeName;

	@ApiModelProperty(value = "经办人证件类型：0-身份证")
	private String consigneeCredentialType;

	@ApiModelProperty(value = "经办人证件号码")
	private String consigneeCredentialNumber;

	@ApiModelProperty(value = "经办人证件开始日期")
	private String consigneeIssDate;

	@ApiModelProperty(value = "经办人证件结束日期yyyyMMdd")
	private String consigneeExpiryDate;

	@ApiModelProperty(value = "经办人手机号码")
	private String consigneeContactNumber;

	@ApiModelProperty(value = "实际收益人")
	private String beneficiary;
}
