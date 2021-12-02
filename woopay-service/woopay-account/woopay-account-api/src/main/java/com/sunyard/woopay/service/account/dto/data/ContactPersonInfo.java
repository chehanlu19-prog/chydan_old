package com.sunyard.woopay.service.account.dto.data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 联系人证件信息
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "联系人信息")
public class ContactPersonInfo {

	@ApiModelProperty(value = "联系人姓名")
	private String name;

	@ApiModelProperty(value = "联系人证件类型：00-身份证")
	private String type;

	@ApiModelProperty(value = "联系人证件人像面照片")
	private String copy;

	@ApiModelProperty(value = "联系人证件国徽面照片")
	private String national;

	@ApiModelProperty(value = "联系人证件号码")
	private String number;

	@ApiModelProperty(value = "联系人证件开始日期")
	private String issDate;

	@ApiModelProperty(value = "联系人证件结束日期")
	private String expiryDate;
}
