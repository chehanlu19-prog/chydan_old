package com.sunyard.woopay.service.account.dto.data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;

/**
 * 控股人信息
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "控股人信息")
public class ControlerPersonInfo {

	@ApiModelProperty(value = "控股股东")
	private String shareholder;
	@ApiModelProperty(value = "实际控制人")
	private String controller;
	@ApiModelProperty(value = "控股人域")
	private ArrayList<ShareholderPart> shareholderPartsList;

	@Data
	private static class ShareholderPart{
		@ApiModelProperty(value = "控股股东姓名")
		private String shareholderName;
		@ApiModelProperty(value = "控股股东证件类型")
		private String shCredentialType;
		@ApiModelProperty(value = "控股股东证件号码")
		private String shCredentialNumber;
		@ApiModelProperty(value = "控股股东证件发证日")
		private String shPersonIssDate;
		@ApiModelProperty(value = "控股股东证件有效期")
		private String shPersonExpiryDate;
	}
}
