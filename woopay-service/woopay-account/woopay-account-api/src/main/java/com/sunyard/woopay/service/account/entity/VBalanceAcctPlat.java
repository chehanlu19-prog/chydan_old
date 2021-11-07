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
 * 平台电子账簿信息表
 *
 * @author daoq.c
 * @date 2021-06-15 16:22:35
 */
@Data
@TableName("v_balance_acct_plat")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "平台电子账簿信息表")
public class VBalanceAcctPlat extends Model<VBalanceAcctPlat> {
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
     * 账户系统编号
     */
    @ApiModelProperty(value="账户系统编号")
    private String accountSysId;
    /**
     * 电子账簿类型：01-提现手续费账簿 02-交易手续费账簿
     */
    @ApiModelProperty(value="电子账簿类型：01-提现手续费账簿 02-交易手续费账簿")
    private String balanceType;
    /**
     * 电子账簿 id 
     */
    @ApiModelProperty(value="电子账簿 id ")
    private String balanceAcctId;
    /**
     * 电子账簿号
     */
    @ApiModelProperty(value="电子账簿号")
    private String balanceAcctNo;
    /**
     * 可提现余额
     */
    @ApiModelProperty(value="可提现余额")
    private BigDecimal settledAmount;
    /**
     * 在途余额
     */
    @ApiModelProperty(value="在途余额")
    private BigDecimal pendingAmount;
    /**
     * 不可用余额
     */
    @ApiModelProperty(value="不可用余额")
    private BigDecimal expensingAmount;
    /**
     * 状态
     */
    @ApiModelProperty(value="状态")
    private String status;
    /**
     * 自定义参数
     */
    @ApiModelProperty(value="自定义参数")
    private Object metadata;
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
