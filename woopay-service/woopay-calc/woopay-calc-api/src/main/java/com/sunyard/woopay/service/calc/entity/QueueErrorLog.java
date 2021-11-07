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

package com.sunyard.woopay.service.calc.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 队列异常消息记录表
 *
 * @author wd
 * @date 2021-07-23 15:47:34
 */
@Data
@TableName("queue_error_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "队列异常消息记录表")
public class QueueErrorLog extends Model<QueueErrorLog> {
private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId
    @ApiModelProperty(value="主键id")
    private String id;
    /**
     * 队列名称
     */
    @ApiModelProperty(value="队列名称")
    private String queueName;
    /**
     * 错误码
     */
    @ApiModelProperty(value="错误码")
    private String errorCode;
    /**
     * 错误信息
     */
    @ApiModelProperty(value="错误信息")
    private String errorMsg;
    /**
     * 队列消息内容
     */
    @ApiModelProperty(value="队列消息内容")
    private String message;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createTime;
    /**
     * 处理标志（未处理-0  已处理-1）
     */
    @ApiModelProperty(value="处理标志（未处理-0  已处理-1）")
    private String dealFlag;
    }
