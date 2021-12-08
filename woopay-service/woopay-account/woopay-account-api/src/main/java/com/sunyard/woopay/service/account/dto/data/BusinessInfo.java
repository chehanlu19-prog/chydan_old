package com.sunyard.woopay.service.account.dto.data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 营业执照信息
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "营业执照信息")
public class BusinessInfo {

    @ApiModelProperty(value = "公司名称")
    private String companyName;
    @ApiModelProperty(value = "公司简称")
    private String shortCompanyName;
    @ApiModelProperty(value = "营业执照扫描件")
    private String copy;
    @ApiModelProperty(value = "营业执照注册号")
    private String number;
    @ApiModelProperty(value = "营业执照注册地址")
    private String companyAddress;
    @ApiModelProperty(value = "营业执照证件开始日期")
    private String issDate;
    @ApiModelProperty(value = "营业执照证件结束日期")
    private String expiryDate;
}
