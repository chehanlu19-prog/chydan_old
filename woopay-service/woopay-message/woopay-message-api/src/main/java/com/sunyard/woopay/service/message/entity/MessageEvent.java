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
 * 消息事件
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:48
 */
@Data
@TableName("message_event")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "消息事件")
public class MessageEvent extends Model<MessageEvent> {
    private static final long serialVersionUID = 1L;

    /**
     * 事件编号
     */
    @TableId
    @ApiModelProperty(value = "事件编号")
    private String eventId;
    /**
     * 事件名称
     */
    @ApiModelProperty(value = "事件名称")
    private String eventName;
    /**
     * 事件描述
     */
    @ApiModelProperty(value = "事件描述")
    private String eventDescription;
    /**
     * 基础参数编号
     */
    @ApiModelProperty(value = "基础参数编号")
    private String basicParamId;
    /**
     * 路由参数编号
     */
    @ApiModelProperty(value = "路由参数编号")
    private String routeParamId;
    /**
     * 加密参数编号
     */
    @ApiModelProperty(value = "加密参数编号")
    private String encryptParamId;
    /**
     * 自定义数据
     */
    @ApiModelProperty(value = "自定义数据")
    private String metaData;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updateTime;

    /**
     * 消息事件基础参数
     */
    @ApiModelProperty(value = "消息事件基础参数")
    private MessageEventBasicParam basicParam;

    /**
     * 消息事件路由参数
     */
    @ApiModelProperty(value = "消息事件路由参数")
    private MessageEventRouteParam routeParam;

    /**
     * 消息事件加密参数
     */
    @ApiModelProperty(value = "消息事件加密参数")
    private MessageEventEncryptParam encryptParam;
}
