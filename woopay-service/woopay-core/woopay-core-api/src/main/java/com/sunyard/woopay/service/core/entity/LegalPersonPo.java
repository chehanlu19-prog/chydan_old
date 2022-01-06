package com.sunyard.woopay.service.core.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 法人证件信息
 */
@Data
@ApiModel(value = "法人信息")
public class LegalPersonPo {

	@ApiModelProperty(value = "实际控股人")
	private String controller;

	@ApiModelProperty(value = "控股股东")
	private String shareholder;

	@ApiModelProperty(value = "法人姓名")
	private String legalPersonName;

	@ApiModelProperty(value = "法人邮箱")
	private String legalPersonEmail;

	@ApiModelProperty(value = "法人证件发证日")
	private String legalPersonIssDate;

	@ApiModelProperty(value = "法人证件类型：0-身份证2-外国护照5-港澳居民来往内地通行证6-台湾居民来往大陆通行证")
	private String legalCredentialType;

	@ApiModelProperty(value = "法人证件号码")
	private String legalCredentialNumber;

	@ApiModelProperty(value = "法人证件到期日")
	private String legalPersonExpiryDate;

	@ApiModelProperty(value = "法人联系电话")
	private String legalPersonContactNumber;
}
