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

package com.sunyard.woopay.service.message.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 消息事件通知记录
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:48
 */
@Data
@TableName("message_event_notify_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "消息事件通知记录")
public class MessageEventNotifyLog extends Model<MessageEventNotifyLog> {
private static final long serialVersionUID = 1L;

    /**
     * 日志编号
     */
    @TableId
    @ApiModelProperty(value="日志编号")
    private String logId;
    /**
     * 系统编号
     */
    @ApiModelProperty(value="系统编号")
    private String systemId;
    /**
     * 任务编号
     */
    @ApiModelProperty(value="任务编号")
    private String taskId;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private String eventId;
    /**
     * 通知日期yyyyMMdd
     */
    @ApiModelProperty(value="通知日期yyyyMMdd")
    private String notifyDate;
    /**
     * 通知时间HHmmss
     */
    @ApiModelProperty(value="通知时间HHmmss")
    private String notifyTime;
    /**
     * 通知结果: I-通知中 S-通知成功 F-通知失败
     */
    @ApiModelProperty(value="通知结果: I-通知中 S-通知成功 F-通知失败")
    private String result;
    /**
     * 通知结果描述
     */
    @ApiModelProperty(value="通知结果描述")
    private String resultDescription;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private String metaData;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updateTime;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private String destination;
    }
