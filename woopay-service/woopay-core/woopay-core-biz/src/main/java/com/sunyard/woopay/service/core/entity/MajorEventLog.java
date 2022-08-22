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

package com.sunyard.woopay.service.core.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 重要事件记录表
 * 没有用到
 * @author wd
 * @date 2021-07-19 20:20:28
 */
@Data
@TableName("major_event_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "重要事件记录表")
public class MajorEventLog extends Model<MajorEventLog> {
private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId
    @ApiModelProperty(value="主键id")
    private String id;
    /**
     * 任务开始时间
     */
    @ApiModelProperty(value="任务开始时间")
    private LocalDateTime startTime;
    /**
     * 任务结束时间
     */
    @ApiModelProperty(value="任务结束时间")
    private LocalDateTime endTime;
	/**
	 * 事件代码
	 */
	@ApiModelProperty(value="事件代码")
	private String eventCode;
    /**
     * 事件名称
     */
    @ApiModelProperty(value="事件名称")
    private String eventName;
    /**
     * 事件结果 （S-成功 F-失败）
     */
    @ApiModelProperty(value="事件结果 （S-成功 F-失败）")
    private String result;
    /**
     * 错误码 （当事件结果为失败时记录）
     */
    @ApiModelProperty(value="错误码 （当事件结果为失败时记录）")
    private String errorCode;
    /**
     * 错误信息
     */
    @ApiModelProperty(value="错误信息")
    private String errorMsg;
    /**
     * 是否发送通知（Y-是 N-否）
     */
    @ApiModelProperty(value="是否发送通知（Y-是 N-否）")
    private String sendMessageFlag;
    }
