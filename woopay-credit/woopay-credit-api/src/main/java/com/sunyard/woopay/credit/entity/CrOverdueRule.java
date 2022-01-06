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

package com.sunyard.woopay.credit.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 逾期费用规则表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:17
 */
@Data
@TableName("cr_overdue_rule")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "逾期费用规则表")
public class CrOverdueRule extends Model<CrOverdueRule> {
private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String overdueRuleId;
    /**
     * 用户星级
     */
    @ApiModelProperty(value="用户星级")
    private String userStar;
    /**
     * 逾期时长单位
     */
    @ApiModelProperty(value="逾期时长单位")
    private String overdueUnit;
    /**
     * 逾期时长值
     */
    @ApiModelProperty(value="逾期时长值")
    private String overdueValue;
    /**
     * 计费公式
     */
    @ApiModelProperty(value="计费公式")
    private String formula;
    /**
     * 规则状态
     */
    @ApiModelProperty(value="规则状态")
    private String ruleStatus;
    /**
     * 规则生效时间
     */
    @ApiModelProperty(value="规则生效时间")
    private LocalDateTime ruleEffectTime;
    /**
     * 规则失效时间
     */
    @ApiModelProperty(value="规则失效时间")
    private LocalDateTime ruleInvalidTime;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;
    /**
     * 修改时间
     */
    @ApiModelProperty(value="修改时间")
    private LocalDateTime updatedTime;
    }
