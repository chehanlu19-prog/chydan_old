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
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 资方放款取消通知表
 *
 * @author pigx code generator
 * @date 2022-05-30 17:14:31
 */
@Data
@TableName("cr_loan_cancel_notify")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "资方放款取消通知表")
public class CrLoanCancelNotify extends Model<CrLoanCancelNotify> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 资方编号，与core_organ_info表ORGAN_ID关联
     */
    @ApiModelProperty(value="资方编号，与core_organ_info表ORGAN_ID关联")
    private String funderId;

    /**
     * 资方名称
     */
    @ApiModelProperty(value="资方名称")
    private String funderName;

    /**
     * 订单号
     */
    @ApiModelProperty(value="订单号")
    private String orderId;

    /**
     * 收买撤销发生时间
     */
    @ApiModelProperty(value="收买撤销发生时间")
    private LocalDateTime changedTime;

    /**
     * 客户号
     */
    @ApiModelProperty(value="客户号")
    private String customerId;

    /**
     * 需退款给资金方的金额
     */
    @ApiModelProperty(value="需退款给资金方的金额")
    private BigDecimal refundAmt;

    /**
     * 还款计划列表
     */
	@TableField(typeHandler = JacksonTypeHandler.class)
    @ApiModelProperty(value="还款计划列表")
    private Object repayPlanList;

    /**
     * 收买撤销发生原因
     */
    @ApiModelProperty(value="收买撤销发生原因")
    private String reason;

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
