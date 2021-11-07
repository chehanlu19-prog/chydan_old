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
 * 提现流水表
 *
 * @author pigx code generator
 * @date 2021-04-01 16:55:31
 */
@Data
@TableName("v_acct_withdrawals_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "提现流水表")
public class VWithdrawalsLog extends Model<VWithdrawalsLog> {
private static final long serialVersionUID = 1L;
    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String withdrawalsId;
    /**
     * 请求提现订单号
     */
    @ApiModelProperty(value="请求提现订单号")
    private String reqWithdrawalsId;
    /**
     * 业务系统编号
     */
    @ApiModelProperty(value="业务系统编号")
    private String bizSysId;
    /**
     * 用户号
     */
    @ApiModelProperty(value="用户号")
    private String bizUsrId;
    /**
     * 电子账簿 ID
     */
    @ApiModelProperty(value="电子账簿 ID")
    private String balanceAcctId;
    /**
     * 提现金额
     */
    @ApiModelProperty(value="提现金额")
    private BigDecimal amount;
    /**
     * 手续费
     */
    @ApiModelProperty(value="手续费")
    private BigDecimal feeAmount;
    /**
     * 业务类型
     */
    @ApiModelProperty(value="业务类型")
    private String businessType;
    /**
     * 银行账户信息
     */
    @ApiModelProperty(value="银行账户信息")
    private Object bankAcctInfo;
    /**
     * 提现状态
     */
    @ApiModelProperty(value="提现状态")
    private String status;
    /**
     * 查询标识：0-否 1-是
     */
    @ApiModelProperty(value="查询标识：0-否 1-是")
    private String queryFlag;
    /**
     * 通知标识：0-未通知 1-已通知
     */
    @ApiModelProperty(value="通知标识：0-未通知 1-已通知")
    private String notifyFlag;
    /**
     * 返回数据
     */
    @ApiModelProperty(value="返回数据")
    private Object refBackData;
    /**
     * 返回订单号
     */
    @ApiModelProperty(value="返回订单号")
    private String refBackId;
    /**
     * 错误码
     */
    @ApiModelProperty(value="错误码")
    private String errCode;
    /**
     * 错误信息
     */
    @ApiModelProperty(value="错误信息")
    private String errMessage;
    /**
     * 自定义参数
     */
    @ApiModelProperty(value="自定义参数")
    private Object metadata;
    /**
     * 提现日期
     */
    @ApiModelProperty(value="提现日期")
    private String txnDate;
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
