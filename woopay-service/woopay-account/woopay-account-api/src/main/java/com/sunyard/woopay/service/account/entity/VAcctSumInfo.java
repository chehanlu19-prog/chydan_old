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

package com.sunyard.woopay.service.account.entity;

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
 * 虚拟账务每日交易汇总表
 *
 * @author daoq.c
 * @date 2021-08-16 11:32:02
 */
@Data
@TableName("v_acct_sum_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "虚拟账务每日交易汇总表")
public class VAcctSumInfo extends Model<VAcctSumInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 记账日期
     */
    @TableId
    @ApiModelProperty(value="记账日期")
    private String acctDate;
    /**
     * 支付总金额
     */
    @ApiModelProperty(value="支付总金额")
    private BigDecimal payAmount;
    /**
     * 支付总笔数
     */
    @ApiModelProperty(value="支付总笔数")
    private String payCount;
    /**
     * 下账总金额
     */
    @ApiModelProperty(value="下账总金额")
    private BigDecimal refundAmount;
    /**
     * 下账总笔数
     */
    @ApiModelProperty(value="下账总笔数")
    private String refundCount;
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
