package com.sunyard.woopay.service.account.dto.detail.info;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 实际控制企业信息
 * Created by Administrator on 2021/3/24 0024.
 */
@Getter
@Setter
@ApiModel(value = "实际控制企业信息")
public class HoldingCompanyInfo {

    /**
     * 股东类型
     */
    @ApiModelProperty(value = "股东类型")
    private String type;

    /**
     * 实际控制企业名称
     */
    @ApiModelProperty(value = "实际控制企业名称")
    private String name;

    /**
     * 实际控制企业营业执照号
     */
    @ApiModelProperty(value = "实际控制企业营业执照号")
    private String licenseNumber;

    /**
     * 实际控制企业营业期限
     */
    @ApiModelProperty(value = "实际控制企业营业期限")
    private String licenseValidTime;
}
