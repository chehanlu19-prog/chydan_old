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
 * 交易统计
 *
 * @author wd
 * @date 2021-05-18 15:07:56
 */
@Data

public class TradeStatisticsDto  {

    private String id;

    private String bizSysId;

    private String merchantId;

    private String[] tradeDate;

    private Integer mchTxnNum;

    private BigDecimal mchTxnAmt;

    private Integer mchSuccessNum;

    private BigDecimal mchSuccessAmt;

    private BigDecimal channelSuccessFeeAmt;

    private BigDecimal sysSuccessFeeAmt;

    private BigDecimal mchSuccessActualAmt;

    private LocalDateTime statisticsTime;

    private String flag;
    }
