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
 * 虚拟账务流水主表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:04
 */
@Data
@TableName("v_acct_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "虚拟账务流水主表")
public class VAcctLog extends Model<VAcctLog> {
private static final long serialVersionUID = 1L;

    /**
     * 账务流水号
     */
    @TableId
    @ApiModelProperty(value="账务流水号")
    private String acctId;

    /**
     * 请求账务流水号
     */
    @ApiModelProperty(value="请求账务流水号")
    private String reqAcctId;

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
     * 记账类型
     */
    @ApiModelProperty(value="记账类型")
    private String acctType;
    /**
     * 总金额
     */
    @ApiModelProperty(value="总金额")
    private BigDecimal totalAmount;
    /**
     * 手续费金额
     */
    @ApiModelProperty(value="手续费金额")
    private BigDecimal feeAmount;
    /**
     * 实收金额
     */
    @ApiModelProperty(value="实收金额")
    private BigDecimal actualAmount;
    /**
     * 平台交易流水号
     */
    @ApiModelProperty(value="平台交易流水号")
    private String srcTransId;
    /**
     * 平台交易日期
     */
    @ApiModelProperty(value="平台交易日期")
    private String srcTransDate;
    /**
     * 支付通道流水号
     */
    @ApiModelProperty(value="支付通道流水号")
    private String chnBackId;
    /**
     * 支付成功时间
     */
    @ApiModelProperty(value="支付成功时间")
    private String chnBackTime;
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
     * 账户路由编号
     */
    @ApiModelProperty(value="账户路由编号")
    private String acctRouteId;

    /**
     * 记账状态
     */
    @ApiModelProperty(value="记账状态")
    private String status;

    /**
     * 流程节点
     */
    @ApiModelProperty(value="流程节点")
    private String processNode;

    /**
     * 轮询标识
     */
    @ApiModelProperty(value="轮询标识")
    private String queryFlag;

    /**
     * 通知标识
     */
    @ApiModelProperty(value="通知标识")
    private String notifyFlag;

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
