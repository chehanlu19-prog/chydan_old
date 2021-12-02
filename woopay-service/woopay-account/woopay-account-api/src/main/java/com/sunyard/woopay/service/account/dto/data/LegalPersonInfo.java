package com.sunyard.woopay.service.account.dto.data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 法人信息
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "法人信息")
public class LegalPersonInfo {

	@ApiModelProperty(value = "法人姓名")
	private String name;

	@ApiModelProperty(value = "法人证件类型：00-身份证")
	private String type;

	@ApiModelProperty(value = "法人证件人像面照片")
	private String copy;

	@ApiModelProperty(value = "法人证件国徽面照片")
	private String national;

	@ApiModelProperty(value = "法人证件号码")
	private String number;

	@ApiModelProperty(value = "法人证件开始日期")
	private String issDate;

	@ApiModelProperty(value = "法人证件结束日期")
	private String expiryDate;

	@ApiModelProperty(value = "法人联系电话")
	private String contactNumber;

	@ApiModelProperty(value = "法人邮箱")
	private String email;
}
