package com.sunyard.woopay.service.core.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 个体工商信息
 */
@Data
@ApiModel(value = "个体工商信息")
public class RetailerBussPo {

	@ApiModelProperty(value = "城市")
	private String retailerCity;

	@ApiModelProperty(value = "个体工商字号")
	private String retailerName;

	@ApiModelProperty(value = "经营地址")
	private String retailerAddress;

	@ApiModelProperty(value = "区/县")
	private String retailerDistrict;

	@ApiModelProperty(value = "省份")
	private String retailerProvince;

	@ApiModelProperty(value = "组成形式:10=个人经营 20=家庭经营")
	private String retailerFormation;

	@ApiModelProperty(value = "个体工商注册号码")
	private String retailerRegNumber;

	@ApiModelProperty(value = "个体工商经营范围")
	private String retailerBusinessScope;

	@ApiModelProperty(value = "个体工商执照发证日")
	private String retailerLicenseIssDate;

	@ApiModelProperty(value = "个体工商执照到期日")
	private String retailerLicenseExpiryDate;
}
