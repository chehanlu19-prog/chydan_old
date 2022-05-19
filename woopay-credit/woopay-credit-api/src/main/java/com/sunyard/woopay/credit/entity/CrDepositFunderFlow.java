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

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 保证金资方流水表
 *
 * @author pigx code generator
 * @date 2022-04-28 10:32:42
 */
@Data
@TableName("cr_deposit_funder_flow")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "保证金资方流水表")
public class CrDepositFunderFlow extends Model<CrDepositFunderFlow> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 资方id,与core_organ_info的organ_id关联
     */
    @ApiModelProperty(value="资方id,与core_organ_info的organ_id关联")
    private String funderId;

    /**
     * 资方名称
     */
    @ApiModelProperty(value="资方名称")
    private String funderName;

	/**
	 * 操作者 默认系统
	 */
	@ApiModelProperty(value="操作者")
	private String operator;

    /**
     * 变动发生时间
     */
    @ApiModelProperty(value="变动发生时间")
    private LocalDateTime changedTime;

    /**
     * 通知类型，1-冻结 2-逾期抵扣 3-收买撤销抵扣 4-解冻   5-充值 6-收买撤销解冻
     */
    @ApiModelProperty(value="通知类型，1-冻结 2-逾期抵扣 3-收买撤销抵扣 4-解冻     5-充值")
		private String noticeType;

    /**
     * 当前保证金比例
     */
    @ApiModelProperty(value="当前保证金比例")
    private BigDecimal depositRatio;


    /**
     * 保证金可用金额
     */
    @ApiModelProperty(value="保证金可用金额")
    private BigDecimal usableAmt;

    /**
     * 保证金冻结余额
     */
    @ApiModelProperty(value="保证金冻结余额")
    private BigDecimal frozenAmt;

    /**
     * 可用余额变动的金额，带负号表示减少，无符号表示增多
     */
    @ApiModelProperty(value="可用余额变动的金额，带负号表示减少，无符号表示增多")
    private BigDecimal changeUsableAmt;

    /**
     * 冻结金额变动的金额，带负号表示减少，无符号表示增多
     */
    @ApiModelProperty(value="冻结金额变动的金额，带负号表示减少，无符号表示增多")
    private BigDecimal changeFrozenAmt;

    /**
     * 订单号
     */
    @ApiModelProperty(value="订单号")
    private String orderId;

    /**
     * 还款计划列表
     */
	@TableField(typeHandler = JacksonTypeHandler.class)
    @ApiModelProperty(value="还款计划列表")
    private Object repayPlanList;

	/**
	 * 备注
	 */
	@ApiModelProperty(value="备注")
	private String remark;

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

	/**
	 * 逻辑删除
	 */
	@ApiModelProperty(value="逻辑删除 0未删  1已删")
	private String deletedFlag;

}
