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

package com.sunyard.woopay.service.recon.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 对账基础参数配置表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Data
@TableName("boa_event_param_basic")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账基础参数配置表")
public class BoaEventParamBasic extends Model<BoaEventParamBasic> {
private static final long serialVersionUID = 1L;

    /**
     * 事件ID
     */
    @TableId
    @ApiModelProperty(value="事件ID")
    private String basicParamId;
    /**
     * 对账结果通知（Y-已通知 N-未通知）
     */
    @ApiModelProperty(value="对账结果通知（Y-已通知 N-未通知）")
    private String isNotify;
    /**
     * 生成对账结果文件（Y-是 N-否）
     */
    @ApiModelProperty(value="生成对账结果文件（Y-是 N-否）")
    private String isCreate;

	/**
	 * 平台提供对账单文件类型：01-csv 02-excel
	 */
	@ApiModelProperty(value="平台提供对账单文件类型：01-csv 02-excel")
	private String billFileType;

    /**
     * 自定义参数
     */
    @ApiModelProperty(value="自定义参数")
    private Object metadata;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;
    }
