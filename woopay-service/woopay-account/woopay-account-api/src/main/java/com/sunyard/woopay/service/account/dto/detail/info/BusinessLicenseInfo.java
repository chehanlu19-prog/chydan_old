package com.sunyard.woopay.service.account.dto.detail.info;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 营业执照信息
 * Created by Administrator on 2021/3/24 0024.
 */
@Getter
@Setter
@ApiModel(value = "营业执照信息")
public class BusinessLicenseInfo {

    /**
     * 营业执照扫描件
     */
    @ApiModelProperty(value = "营业执照扫描件")
    private String copy;

    /**
     * 营业执照注册号
     */
    @ApiModelProperty(value = "营业执照注册号")
    private String number;

    /**
     * 营业执照公司名称
     */
    @ApiModelProperty(value = "营业执照公司名称")
    private String companyName;

    /**
     * 营业执照注册地址
     */
    @ApiModelProperty(value = "营业执照注册地址")
    private String companyAddress;

    /**
     * 营业期限
     */
    @ApiModelProperty(value = "营业期限")
    private String validTime;
}
