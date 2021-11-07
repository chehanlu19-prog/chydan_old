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

package com.sunyard.woopay.service.payment.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 电子账簿信息表
 *
 * @author hwx
 * @date 2021-03-18 10:50:25
 */
@Data
public class VBalanceAcctDto {


    private String subBalanceAcctId;

    private String balanceAcctId;

    private String bizUserId;

    private String refSysId;

    private String refSysUserId;

    private String refBalanceAcctId;

    private String refBalanceAcctNo;

    private BigDecimal settledAmount;

    private BigDecimal pendingAmount;

    private BigDecimal expensingAmount;

    private String status;

    private Object metadata;

    private String[] createdTime;

    private LocalDateTime updatedTime;
    }
