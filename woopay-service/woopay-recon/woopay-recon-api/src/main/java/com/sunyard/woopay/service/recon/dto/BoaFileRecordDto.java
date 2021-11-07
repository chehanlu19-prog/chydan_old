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

import java.time.LocalDateTime;

/**
 * 对账文件生成记录表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Data

public class BoaFileRecordDto  {



    private String id;

    private String bizSysId;

    private String bizUserId;

    private String eventId;

    private String[] boaDate;

    private String fileName;

    private String bucketName;

    private String type;

    private Long fileSize;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
    }
