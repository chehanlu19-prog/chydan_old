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

package com.sunyard.woopay.service.payment.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 重要事件日志表
 *
 * @author pigx code generator
 * @date 2020-12-29 09:23:24
 */
@Data
@TableName("biz_major_event_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "重要事件日志表")
public class BizMajorEventLog extends Model<BizMajorEventLog> {
private static final long serialVersionUID = 1L;

    /**
     * 事件流水号
     */
    @TableId
    @ApiModelProperty(value="事件流水号")
    private String id;
    /**
     * 事件类型:1-支付对账 2-结算对账
     */
    @ApiModelProperty(value="事件类型:1-支付对账 2-结算对账")
    private String type;
    /**
     * 事件标题
     */
    @ApiModelProperty(value="事件标题")
    private String title;
    /**
     * 服务ID
     */
    @ApiModelProperty(value="服务ID")
    private String serviceId;
    /**
     * 主机地址
     */
    @ApiModelProperty(value="主机地址")
    private String remoteAddr;
    /**
     * 请求路径
     */
    @ApiModelProperty(value="请求路径")
    private String requestUri;
    /**
     * 请求方法：POST、GET
     */
    @ApiModelProperty(value="请求方法：POST、GET")
    private String method;
    /**
     * 执行参数
     */
    @ApiModelProperty(value="执行参数")
    private String params;
    /**
     * 异常信息
     */
    @ApiModelProperty(value="异常信息")
    private String exception;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime crtTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updTime;
    }
