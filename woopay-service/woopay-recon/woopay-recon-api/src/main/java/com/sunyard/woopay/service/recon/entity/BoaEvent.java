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

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 对账事件表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Data
@TableName("boa_event")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账事件表")
public class BoaEvent extends Model<BoaEvent> {
private static final long serialVersionUID = 1L;

    /**
     * 事件ID
     */
    @TableId
    @ApiModelProperty(value="事件ID")
    private String eventId;
	/**
	 * 事件类型：ALIPAY-支付宝  WXPAY-微信  UNIONPAY-银联
	 */
	@ApiModelProperty(value="事件类型：ALIPAY-支付宝  WXPAY-微信  UNIONPAY-银联")
	private String eventType;
    /**
     * 事件名称
     */
    @ApiModelProperty(value="事件名称")
    private String eventName;
    /**
     * 事件描述
     */
    @ApiModelProperty(value="事件描述")
    private String eventDescription;
    /**
     * 事件基础配置
     */
    @ApiModelProperty(value="事件基础配置")
    private String basicParamId;
    /**
     * 通道编号
     */
    @ApiModelProperty(value="通道编号")
    private String channelParamId;
    /**
     * 自定义数据（JSON）
     */
    @ApiModelProperty(value="自定义数据（JSON）")
    private Object metadata;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;
    /**
     * 修改时间
     */
    @ApiModelProperty(value="修改时间")
    private LocalDateTime updatedTime;

	/**
	 * 通道配置
	 */
    @TableField(exist = false)
	@ApiModelProperty(value="通道配置")
    private BoaEventParamChannel boaEventParamChannel;
    }
