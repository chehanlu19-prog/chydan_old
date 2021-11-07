package com.sunyard.woopay.service.account.dto.detail.info;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 组织机构代码证
 * Created by Administrator on 2021/3/24 0024.
 */
@Getter
@Setter
@ApiModel(value = "组织机构代码证")
public class OrganizationCertInfo {

    /**
     * 组织机构代码证照片
     */
    @ApiModelProperty(value = "组织机构代码证照片")
    private String copy;

    /**
     * 组织机构代码
     */
    @ApiModelProperty(value = "组织机构代码")
    private String number;

    /**
     * 组织机构代码有效期限
     */
    @ApiModelProperty(value = "组织机构代码有效期限")
    private String validTime;
}
