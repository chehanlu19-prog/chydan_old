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

/**
 * 担保结算统计
 *
 * @author pigx code generator
 * @date 2021-07-13 17:07:47
 */
@Data
public class GuaranteeConfirmStatisticDto {



    private String id;

    private String bizSysId;

    private String bizUsrId;

    private Integer confirmNum;

    private BigDecimal confirmAmt;

    private String[] statisticsTime;

    private String[] acctDate;

    private Integer confirmNumSucc;

    private BigDecimal confirmAmtSucc;
    }

