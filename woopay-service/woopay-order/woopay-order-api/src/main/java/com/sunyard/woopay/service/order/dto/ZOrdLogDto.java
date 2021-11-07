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

package com.sunyard.woopay.service.order.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单交易主表流水
 *
 * @author hwx
 * @date 2021-01-27 16:23:31
 */
@Data
public class ZOrdLogDto {

    private String id;

    private String bizSysId;

    private String bizUsrId;

    private String payOrdId;

    private String reqOrdId;

    private String bizType;

    private String ordType;

    private String settleType;

    private String terminalType;

    private String appType;

    private String terminalIp;

    private String ordSource;

    private String subject;

    private BigDecimal ordAmt;

    private BigDecimal sysPayAmt;

    private BigDecimal sysDiscountAmt;

    private BigDecimal channelPayAmt;

    private BigDecimal channelDiscountAmt;

    private BigDecimal feeAmt;

    private String reqDate;

    private String reqTime;

    private String returnUrl;

    private String notifyUrl;

    private String quitUrl;

    private String overTime;

    private String payEndTime;

    private String txnStatus;

    private Integer refundCnt;

    private BigDecimal refundAmt;

    private String chkStatus;

    private String chkDate;

    private String acctStatus;

    private String acctDate;

    private String gateBankId;

    private String remark;

    private String crtDate;

    private String[] crtTime;

    private LocalDateTime updTime;
    }
