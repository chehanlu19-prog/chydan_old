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

package com.sunyard.woopay.service.calc.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 业务系统信息表
 *
 * @author daoq.c
 * @date 2021-7-21 10:08:36
 */
@Data
@ApiModel(value = "业务系统信息表")
public class BizSysInfoDto {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private String id;
    /**
     * 业务系统ID
     */
    @ApiModelProperty(value = "业务系统ID")
    private String bizSysId;
    /**
     * 业务系统名称
     */
    @ApiModelProperty(value = "业务系统名称")
    private String name;
    /**
     * 业务系统类型：A-电商平台 B-供应链平台
     */
    @ApiModelProperty(value = "业务系统类型：A-电商平台 B-供应链平台")
    private String type;
    /**
     * 排序
     */
    @ApiModelProperty(value = "排序")
    private Integer sort;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime crtTime;
    /**
     * 修改时间
     */
    @ApiModelProperty(value = "修改时间")
    private LocalDateTime updTime;
    /**
     * 状态：N-正常 C-关闭
     */
    @ApiModelProperty(value = "状态：N-正常 C-关闭")
    private String status;

    /**
     * 支付通道id
     */
    @ApiModelProperty(value = "支付通道id")
    private String gateChnId;
}
