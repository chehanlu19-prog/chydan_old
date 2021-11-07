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

import java.time.LocalDateTime;

/**
 * 账户进件申请流水表
 *
 * @author pigx code generator
 * @date 2021-03-24 10:24:25
 */
@Data

public class VAccountApplyLogDto {

    private String applyId;

    private String bizSysId;

    private String bizUsrId;

    private String userType;

    private String applyType;

    private String accountRouteId;

    private String reqApplyId;

    private Object reqApplyData;

    private String status;

    private String backApplyId;

    private Object backData;

    private String errCode;

    private String errMessage;

    private String[] createdTime;

    private LocalDateTime updatedTime;
    }
