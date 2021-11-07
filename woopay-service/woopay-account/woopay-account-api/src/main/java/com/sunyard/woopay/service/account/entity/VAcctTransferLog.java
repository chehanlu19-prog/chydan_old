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
 * 虚拟账转账流水表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:05
 */
@Data
@TableName("v_acct_transfer_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "虚拟账转账流水表")
public class VAcctTransferLog extends Model<VAcctTransferLog> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String acctTransferId;
    /**
     * 分账订单号
     */
    @ApiModelProperty(value="分账订单号")
    private String transferOrderId;
    /**
     * 记账类型
     */
    @ApiModelProperty(value="记账类型")
    private String acctType;

    /**
     * 交易类型
     */
    @ApiModelProperty(value="交易类型")
    private String txnType;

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
     * 交易金额
     */
    @ApiModelProperty(value="交易金额")
    private BigDecimal amount;
    /**
     * 付款电子账簿 ID
     */
    @ApiModelProperty(value="付款电子账簿 ID")
    private String payBalanceAcctId;
    /**
     * 收款电子账簿 ID
     */
    @ApiModelProperty(value="收款电子账簿 ID")
    private String recvBalanceAcctId;
    /**
     * 外部付款电子账簿 ID
     */
    @ApiModelProperty(value="外部付款电子账簿 ID")
    private String refPayBalanceAcctId;
    /**
     * 外部收款电子账簿 ID
     */
    @ApiModelProperty(value="外部收款电子账簿 ID")
    private String refRecvBalanceAcctId;
    /**
     * 支付类型
     */
    @ApiModelProperty(value="支付类型")
    private String gateBankId;
    /**
     * 支付通道
     */
    @ApiModelProperty(value="支付通道")
    private String gateChnId;
    /**
     * 平台交易流水号
     */
    @ApiModelProperty(value="平台交易流水号")
    private String srcTransId;
    /**
     * 扩展字段
     */
    @ApiModelProperty(value="扩展字段")
    private Object extra;
    /**
     * 状态
     */
    @ApiModelProperty(value="状态")
    private String status;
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
}
