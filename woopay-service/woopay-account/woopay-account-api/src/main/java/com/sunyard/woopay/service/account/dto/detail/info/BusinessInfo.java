package com.sunyard.woopay.service.account.dto.detail.info;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 企业信息
 * Created by Administrator on 2021/3/24 0024.
 */
@Getter
@Setter
@ApiModel(value = "企业信息")
public class BusinessInfo {

    /**
     * 企业分类大类
     */
    @ApiModelProperty(value = "企业分类大类")
    private String type;

    /**
     * 企业分类细分
     */
    @ApiModelProperty(value = "企业分类细分")
    private String subType;

    /**
     * 企业经济成分
     */
    @ApiModelProperty(value = "企业经济成分")
    private String economy;

    /**
     * 企业规模
     */
    @ApiModelProperty(value = "企业规模")
    private String scale;
}
