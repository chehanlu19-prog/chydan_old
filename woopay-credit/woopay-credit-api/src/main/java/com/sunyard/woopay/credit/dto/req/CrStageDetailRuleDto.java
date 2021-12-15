/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */

package com.sunyard.woopay.credit.dto.req;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 分期规则明细表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "分期规则明细表")
public class CrStageDetailRuleDto extends Model<CrStageDetailRuleDto> {
private static final long serialVersionUID = 1L;

    /**
     * 规则类型
     */
    @ApiModelProperty(value="规则类型 0-账单分期 1-灵活分期")
    private String ruleType;
    /**
     * 规则名称
     */
    @ApiModelProperty(value="规则名称")
    private String ruleName;
    /**
     * 规则内容
     */
    @ApiModelProperty(value="规则内容")
    private RuleContent ruleContent;
    /**
     * 规则描述
     */
    @ApiModelProperty(value="规则描述")
    private String ruleDesc;
    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人")
    private String createdUserId;
}
