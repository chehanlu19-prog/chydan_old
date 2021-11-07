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

package com.sunyard.woopay.service.account.dto.retry;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 担保交易，补账重试DTO
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:05
 */
@Data
public class VAcctConsumeLogDto implements Serializable {

    /**
     * 主键
     */
    @ApiModelProperty(value="主键")
    private String acctConsumeId;

    /**
     * 账务流水号
     */
    @ApiModelProperty(value="账务流水号")
    private String acctId;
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
     * 账户路由编号
     */
    @ApiModelProperty(value="账户路由编号")
    private String acctRouteId;

    /**
     * 平台交易日期
     */
    @ApiModelProperty(value="平台交易日期")
    private String srcTransDate;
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
     * 支付成功时间
     */
    @ApiModelProperty(value="支付成功时间")
    private String backSeqTime;
}
