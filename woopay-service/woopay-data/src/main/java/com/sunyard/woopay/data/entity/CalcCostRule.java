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

package com.sunyard.woopay.data.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 计费规则信息表
 *
 * @author pigx code generator
 * @date 2021-12-05 18:10:14
 */
@Data
@TableName("calc_cost_rule")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "计费规则信息表")
public class CalcCostRule extends Model<CalcCostRule> {

    private static final long serialVersionUID = 1L;

    /**
     * 规则编号
     */
    @TableId
    @ApiModelProperty(value="规则编号")
    private String ruleId;

    /**
     * 规则名称
     */
    @ApiModelProperty(value="规则名称")
    private String ruleName;

    /**
     * 所属源类型
     */
    @ApiModelProperty(value="所属源类型")
    private String blngSrcType;

    /**
     * 所属源编号
     */
    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    /**
     * 所属通道编号
     */
    @ApiModelProperty(value="所属通道编号")
    private String blngGalleryNo;

    /**
     * 计费类型
     */
    @ApiModelProperty(value="计费类型")
    private String type;

    /**
     * 计费类目
     */
    @ApiModelProperty(value="计费类目")
    private String category;

    /**
     * 计费公式
     */
    @ApiModelProperty(value="计费公式")
    private String formula;

    /**
     * 状态
     */
    @ApiModelProperty(value="状态")
    private String status;

    /**
     * 删除标记
     */
    @ApiModelProperty(value="删除标记")
    private String deletedFlag;

	/**
	 * 支付方式编号
	 */
	@ApiModelProperty(value = "支付方式编号")
	private String payMethId;

	/**
	 * 支付产品类型
	 */
	@ApiModelProperty(value = "支付产品类型")
	private String payChannel;

    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人")
    private String createdUserId;

    /**
     * 变更人
     */
    @ApiModelProperty(value="变更人")
    private String updatedUserId;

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
