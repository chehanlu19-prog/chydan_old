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
 * 消息事件路由参数
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:48
 */
@Data
@TableName("message_event_route_param")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "消息事件路由参数")
public class MessageEventRouteParam extends Model<MessageEventRouteParam> {
private static final long serialVersionUID = 1L;

    /**
     * 路由参数编号
     */
    @TableId
    @ApiModelProperty(value="路由参数编号")
    private String routeParamId;
    /**
     * 路由参数名称
     */
    @ApiModelProperty(value="路由参数名称")
    private String routeParamName;
    /**
     * 路由组件：http/https/email/sms
     */
    @ApiModelProperty(value="路由组件：http/https/email/sms")
    private String routeComponent;
    /**
     * 路由类型：S-静态地址 D-动态地址
     */
    @ApiModelProperty(value="路由类型：S-静态地址 D-动态地址")
    private String routeType;
    /**
     * 路由目标，条件选输，route_type为S时必输:url/email地址/手机号码
     */
    @ApiModelProperty(value="路由目标，条件选输，route_type为S时必输:url/email地址/手机号码")
    private String routeDestination;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private String metaData;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private LocalDateTime createTime;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private LocalDateTime updateTime;
    }
