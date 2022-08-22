package com.sunyard.woopay.service.core.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 个体工商户经营者证件信息
 */
@Data
@ApiModel(value = "个体经营者信息")
public class RetailerCertPo {

	@ApiModelProperty(value = "经营者姓名")
	private String managerName;

	@ApiModelProperty(value = "经营者证件发证期日")
	private String managerIssDate;

	@ApiModelProperty(value = "经营者证件到期日")
	private String managerExpiryDate;

	@ApiModelProperty(value = "经营者职业")
	private String managerOccupation;

	@ApiModelProperty(value = "经营者证件类型：0-身份证")
	private String managerCredentialType;

	@ApiModelProperty(value = "经营者证件号码")
	private String managerCredentialNumber;

	@ApiModelProperty(value = "经营者身份证地址")
	private String managerCredentialAddress;

	@ApiModelProperty(value = "邮箱")
	private String managerEmail;

	@ApiModelProperty(value = "手机号")
	private String managerContactNumber;
}
