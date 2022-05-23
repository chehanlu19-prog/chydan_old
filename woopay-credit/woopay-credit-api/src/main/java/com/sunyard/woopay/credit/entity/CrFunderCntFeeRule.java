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

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资方计费规则
 *
 * @author pigx code generator
 * @date 2022-05-19 14:43:45
 */
@Data
@TableName("cr_funder_cnt_fee_rule")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "资方计费规则")
public class CrFunderCntFeeRule extends Model<CrFunderCntFeeRule> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 逻辑删除，0未删除，1已删除
     */
    @ApiModelProperty(value="逻辑删除，0未删除，1已删除")
    private String deletedFlag;

    /**
     * 资方编号
     */
    @ApiModelProperty(value="资方编号")
    private String funderId;

    /**
     * 资方名称
     */
    @ApiModelProperty(value="资方名称")
    private String funderName;

    /**
     * 拆蛋出资比例
     */
    @ApiModelProperty(value="拆蛋出资比例")
    private BigDecimal depositRatio;

    /**
     * 保证金预留比例
     */
    @ApiModelProperty(value="保证金预留比例")
    private BigDecimal depositPrerevRatio;

    /**
     * 资金充足率
     */
    @ApiModelProperty(value="资金充足率")
    private BigDecimal depositAdequateRatio;

    /**
     * 可用金额下限
     */
    @ApiModelProperty(value="可用金额下限")
    private BigDecimal minUsableAmt;

    /**
     * 息费费率
     */
    @ApiModelProperty(value="息费费率")
    private BigDecimal interestRatio;

    /**
     * 息费计费规则
     */
    @ApiModelProperty(value="息费计费规则")
    private String interestRatioRule;

	/**
	 * 操作人
	 */
	@ApiModelProperty(value="操作人")
	private String operator;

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
