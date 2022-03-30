package com.sunyard.woopay.service.account.dto.data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 企业信息
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "企业信息")
public class CorporationInfo {

    @ApiModelProperty(value = "企业名称")
    private String corporationName;
    @ApiModelProperty(value = "客户简称")
    private String corporationShort;
    @ApiModelProperty(value = "分类类别")
    private String categoryType;
    @ApiModelProperty(value = "企业邮箱")
    private String corEmail;
    @ApiModelProperty(value = "企业地址")
    private String corAddress;
    @ApiModelProperty(value = "省份")
    private String province;
    @ApiModelProperty(value = "城市")
    private String city;
    @ApiModelProperty(value = "区/县")
    private String district;
    @ApiModelProperty(value = "行业代码")
    private String industryBelongType;
    @ApiModelProperty(value = "通用行业代码")
    private String industry;
    @ApiModelProperty(value = "企业规模，01=大型，02=中型，03=小型，04=微型，98=其他")
    private String scale;
    @ApiModelProperty(value = "企业银行账户")
    private String basicAcctNo;
	@ApiModelProperty(value = "开户许可证核准号")
	private String approvalNo;
	@ApiModelProperty(value = "企业类型，01=企业单位，02=民办非企业单位")
	private String corType;
	@ApiModelProperty(value = "统⼀社会信息证代码")
	private String unifiedSocialCreditCode;
	@ApiModelProperty(value = "统⼀社会信息证代码发证⽇")
	private String allLicenceIssDate;
	@ApiModelProperty(value = "统⼀社会信息证代码有效期")
	private String allLicenceExpiryDate;
}
