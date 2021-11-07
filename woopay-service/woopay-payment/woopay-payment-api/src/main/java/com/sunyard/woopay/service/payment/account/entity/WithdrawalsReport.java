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

package com.sunyard.woopay.service.payment.account.entity;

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
 * 提现交易统计
 *
 * @author pigx code generator
 * @date 2021-06-01 15:01:23
 */
@Data
@TableName("withdrawals_report")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "提现交易统计")
public class WithdrawalsReport extends Model<WithdrawalsReport> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String id;
    /**
     * 业务系统编号
     */
    @ApiModelProperty(value="业务系统编号")
    private String bizSysId;
    /**
     * 商户id
     */
    @ApiModelProperty(value="商户id")
    private String merchantId;
    /**
     * 提现金额
     */
    @ApiModelProperty(value="提现金额")
    private BigDecimal withdrawalAmt;
    /**
     * 提现次数
     */
    @ApiModelProperty(value="提现次数")
    private Integer withdrawalCnt;
    /**
     * 提现手续费
     */
    @ApiModelProperty(value="提现手续费")
    private BigDecimal withdrawalFee;
    /**
     * 提现日期
     */
    @ApiModelProperty(value="提现日期")
    private String withdrawalDate;
    /**
     * 统计时间
     */
    @ApiModelProperty(value="统计时间")
    private LocalDateTime statisticsTime;
    }
