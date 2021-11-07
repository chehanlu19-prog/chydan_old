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

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 重要事件日志表
 *
 * @author pigx code generator
 * @date 2020-12-29 09:23:24
 */
@Data
@ApiModel(value = "重要事件日志表")
public class BizMajorEventLogDto  {

    private String id;


    private String type;

    private String title;

    private String serviceId;

    private String remoteAddr;

    private String requestUri;

    private String method;

    private String params;

    private String exception;

    private String[] crtTime;

    private LocalDateTime updTime;
    }
