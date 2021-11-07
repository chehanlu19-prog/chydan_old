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
 * 电子账簿信息表
 *
 * @author daoq.c
 * @date 2021-04-09 16:08:24
 */
@Data
@TableName("v_balance_acct_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "电子账簿信息表")
public class VBalanceAcctInfo extends Model<VBalanceAcctInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String subBalanceAcctId;
    /**
     * 电子账簿 id 
     */
    @ApiModelProperty(value="电子账簿 id ")
    private String balanceAcctId;
    /**
     * 业务用户号
     */
    @ApiModelProperty(value="业务用户号")
    private String bizUserId;
    /**
     * 外部账户系统
     */
    @ApiModelProperty(value="外部账户系统")
    private String refSysId;
    /**
     * 外部账户系统用户号
     */
    @ApiModelProperty(value="外部账户系统用户号")
    private String refSysUserId;
    /**
     * 外部账户系统电子账簿ID
     */
    @ApiModelProperty(value="外部账户系统电子账簿ID")
    private String refBalanceAcctId;
    /**
     * 外部账户系统电子账簿号 
     */
    @ApiModelProperty(value="外部账户系统电子账簿号 ")
    private String refBalanceAcctNo;
    /**
     * 可用余额
     */
    @ApiModelProperty(value="可用余额")
    private BigDecimal settledAmount;
    /**
     * 在途余额
     */
    @ApiModelProperty(value="在途余额")
    private BigDecimal pendingAmount;

    /**
     * 手续费金额
     */
    @ApiModelProperty(value="手续费金额")
    private BigDecimal feeAllocationAmount;

    /**
     * 不可用余额
     */
    @ApiModelProperty(value="不可用余额")
    private BigDecimal expensingAmount;
    /**
     * 交易授权码
     */
    @ApiModelProperty(value="交易授权码")
    private String password;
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
