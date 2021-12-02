package com.sunyard.woopay.service.account.dto.data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 行业类别信息
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "行业类别信息")
public class IndustryCategoryInfo {

    @ApiModelProperty(value = "分类类别")
    private String categoryType;

    @ApiModelProperty(value = "行业代码")
    private String industryBelongType;

    @ApiModelProperty(value = "通用行业代码")
    private String industry;
}
