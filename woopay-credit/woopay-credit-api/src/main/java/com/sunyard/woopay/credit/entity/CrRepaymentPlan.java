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
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 还款计划表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:21
 */
@Data
@TableName("cr_repayment_plan")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "还款计划表")
public class CrRepaymentPlan extends Model<CrRepaymentPlan> {
private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String repayPlanId;
    /**
     * 借据号
     */
    @ApiModelProperty(value="借据号")
    private String iouId;
    /**
     * 支付订单编号
     */
    @ApiModelProperty(value="支付订单编号")
    private String payOrderId;
    /**
     * 还款订单编号
     */
    @ApiModelProperty(value="还款订单编号")
    private String repayOrderId;
    /**
     * 退款订单编号
     */
    @ApiModelProperty(value="退款订单编号")
    private String refundOrderId;
    /**
     * 客户编号
     */
    @ApiModelProperty(value="客户编号")
    private String customerId;
    /**
     * 资方编号
     */
    @ApiModelProperty(value="资方编号")
    private String funderId;
    /**
     * 通道编号
     */
    @ApiModelProperty(value="通道编号")
    private String galleryId;

	/**
	 * 通道编号
	 */
	@ApiModelProperty(value="支付通道流水号")
	private String galleryOrderId;

    /**
     * 币种
     */
    @ApiModelProperty(value="币种")
    private String currency;
    /**
     * 计划还款日期
     */
    @ApiModelProperty(value="计划还款日期")
    private LocalDateTime planRepayDate;
    /**
     * 计划还款金额
     */
    @ApiModelProperty(value="计划还款金额")
    private BigDecimal planRepayAmt;
    /**
     * 当前期数
     */
    @ApiModelProperty(value="当前期数")
    private Integer currentDay;
    /**
     * 逾期天数
     */
    @ApiModelProperty(value="逾期天数")
    private Integer overdueDay;
    /**
     * 逾期金额
     */
    @ApiModelProperty(value="逾期金额")
    private BigDecimal overdueAmt;
    /**
     * 实际还款日期
     */
    @ApiModelProperty(value="实际还款日期")
    private LocalDateTime actualRepayDate;
    /**
     * 实际还款金额
     */
    @ApiModelProperty(value="实际还款金额")
    private BigDecimal actualRepayAmt;
    /**
     * 还款提醒开始时间
     */
    @ApiModelProperty(value="还款提醒开始时间")
    private LocalDateTime repayRemingStartTime;
    /**
     * 还款状态
     */
    @ApiModelProperty(value="还款状态")
    private String repayStatus;
	/**
	 * 还款通知状态
	 */
	@ApiModelProperty(value="还款状态")
	private String repaynotifyStatus;
	/**
	 * 还款通知次数
	 */
	@ApiModelProperty(value="还款通知次数")
	private int repaynotifyTimes;
	/**
	 * 模版Id
	 */
	@ApiModelProperty(value="模版Id")
	private String templateId;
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
