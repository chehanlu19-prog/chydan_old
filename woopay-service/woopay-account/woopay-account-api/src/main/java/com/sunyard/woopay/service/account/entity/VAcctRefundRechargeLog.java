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
 * 虚拟账退款流水表
 *
 * @author daoq.c
 * @date 2021-04-11 11:28:19
 */
@Data
@TableName("v_acct_refund_recharge_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "虚拟账退款流水表")
public class VAcctRefundRechargeLog extends Model<VAcctRefundRechargeLog> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String refundRechargeId;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private String refundId;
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
     * 退款金额
     */
    @ApiModelProperty(value="退款金额")
    private BigDecimal amount;
    /**
     * 平台交易流水号
     */
    @ApiModelProperty(value="平台交易流水号")
    private String srcTransId;
    /**
     * 支付通道订单号
     */
    @ApiModelProperty(value="支付通道订单号")
    private String backSeqId;
    /**
     * 原渠道返回订单号
     */
    @ApiModelProperty(value="原渠道返回订单号")
    private String oriRefBackId;
    /**
     * 状态
     */
    @ApiModelProperty(value="状态")
    private String status;

    /**
     * 重发标志：N-否 Y-是
     */
    @ApiModelProperty(value="重发标志：N-否 Y-是")
    private String retryFlag;

    /**
     * 通知标志：N-未通知 Y-已通知
     */
    @ApiModelProperty(value="通知标志：N-未通知 Y-已通知")
    private String notifyFlag;

    /**
     * 返回订单号
     */
    @ApiModelProperty(value="返回订单号")
    private String refBackId;
    /**
     * 返回数据
     */
    @ApiModelProperty(value="返回数据")
    private Object refBackData;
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
     * 记账日期（yyyyMMdd）
     */
    @ApiModelProperty(value="记账日期（yyyyMMdd）")
    private String acctDate;

    @ApiModelProperty(value="支付主单号")
    private String acctId;

    @ApiModelProperty(value="支付明细单号")
    private String acctRechargeId;
    }
