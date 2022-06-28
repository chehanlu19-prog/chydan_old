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
 * 保证金资方统计信息表
 *
 * @author pigx code generator
 * @date 2022-04-28 10:32:42
 */
@Data
@TableName("cr_deposit_funder_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "保证金资方统计信息表")
public class CrDepositFunderInfo extends Model<CrDepositFunderInfo> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 资方编号，与core_organ_info关联
     */
    @ApiModelProperty(value="资方编号，与core_organ_info关联")
    private String funderId;

    /**
     * 资方名称
     */
    @ApiModelProperty(value="资方名称")
    private String funderName;

    /**
     * 保证金总金额
     */
    @ApiModelProperty(value="保证金总金额")
    private BigDecimal totalAmt;

    /**
     * 可用余额
     */
    @ApiModelProperty(value="可用余额")
    private BigDecimal usableAmt;

    /**
     * 冻结余额
     */
    @ApiModelProperty(value="冻结余额")
    private BigDecimal frozenAmt;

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

	@ApiModelProperty(value="操作者")
	private String operator;

	@ApiModelProperty(value="对账状态,00 待对账,01对账中,02对账成功,03对账失败")
	private String reconStatus;

	@ApiModelProperty(value="对账时间")
	private LocalDateTime reconTime;

}
