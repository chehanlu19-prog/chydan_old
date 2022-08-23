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
 * 消息事件通知任务
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
@Data
@TableName("notify_task")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "消息事件通知任务")
public class NotifyTask extends Model<NotifyTask> {

    private static final long serialVersionUID = 1L;

    /**
     * 任务编号
     */
    @TableId
    @ApiModelProperty(value="任务编号")
    private String taskId;

    /**
     * 事件编号
     */
    @ApiModelProperty(value="事件编号")
    private String eventId;

    /**
     * 任务参数
     */
    @ApiModelProperty(value="任务参数")
    private String taskParam;

    /**
     * 事件内容
     */
    @ApiModelProperty(value="事件内容")
    private String content;

    /**
     * 任务目标
     */
    @ApiModelProperty(value="任务目标")
    private String destination;

	/**
	 * 用户编号
	 */
	@ApiModelProperty(value="用户编号")
	private String userId;

	/**
	 * 用户类型
	 */
	@ApiModelProperty(value="用户类型")
	private String userType;

    /**
     * 任务执行结果: A-未执行, B-执行中,C-通知失败, D-通知成功，E-回写业务系统失败，F-任务完成，G-等待下次通知
     */
    @ApiModelProperty(value="任务执行结果: A-未执行, B-执行中,C-通知失败, D-通知成功，E-回写业务系统失败，F-任务完成，G-等待下次通知")
    private String result;

    /**
     * 任务结果描述
     */
    @ApiModelProperty(value="任务结果描述")
    private String msg;

    /**
     * sendCnt
     */
    @ApiModelProperty(value="sendCnt")
    private Integer sendCnt;

    /**
     * 下次通知时间
     */
    @ApiModelProperty(value="下次通知时间")
    private String nextNotifyTime;

    /**
     * metaData
     */
    @ApiModelProperty(value="metaData")
    private String metaData;

    /**
     * createdTime
     */
    @ApiModelProperty(value="createdTime")
    private LocalDateTime createdTime;

    /**
     * updatedTime
     */
    @ApiModelProperty(value="updatedTime")
    private LocalDateTime updatedTime;

}
