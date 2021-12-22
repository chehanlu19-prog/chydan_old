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
import com.sunyard.woopay.common.core.annotation.MaxLength;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 分期规则明细表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:07
 */
@Data
@TableName("cr_stage_detail_rule")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "分期规则明细表")
public class CrStageDetailRule extends Model<CrStageDetailRule> {
private static final long serialVersionUID = 1L;

    /**
     * 规则明细编号
     */
    @TableId
    @ApiModelProperty(value="规则明细编号")
    private String ruleDetailId;
    /**
     * 规则类型
     */
    @ApiModelProperty(value="规则类型 0-账单分期 1-灵活分期")
    private String ruleType;
    /**
     * 规则名称
     */
    @ApiModelProperty(value="规则名称")
	@MaxLength(50)
    private String ruleName;
    /**
     * 规则内容
     */
    @ApiModelProperty(value="规则内容")
    private Object ruleContent;
    /**
     * 规则描述
     */
    @ApiModelProperty(value="规则描述")
	@MaxLength(100)
    private String ruleDesc;
    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人")
    private String createdUserId;
    /**
     * 最后更新人
     */
    @ApiModelProperty(value="最后更新人")
    private String updatedUserId;
    /**
     * 删除标记
     */
    @ApiModelProperty(value="删除标记 0-未删除 1-删除")
    private String deletedFlag;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;
    }
