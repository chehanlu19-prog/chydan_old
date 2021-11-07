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

package com.sunyard.woopay.service.recon.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 对账结果汇总表
 *
 * @author pigx code generator
 * @date 2021-05-24 17:54:24
 */
@Data

public class BoaResultDto  {

    private String id;

    private String eventId;

    private String processId;

    private String[] boaDate;

    private BigDecimal payTotalAmount;

    private Integer payTotalCount;

    private BigDecimal refundTotalAmount;

    private Integer refundTotalCount;

    private String metadata;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;

    private String bizSysId;
    }
