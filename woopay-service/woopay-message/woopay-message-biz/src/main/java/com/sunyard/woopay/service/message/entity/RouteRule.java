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

/**
 * 路由规则
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
@Data
@TableName("route_rule")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "路由规则")
public class RouteRule extends Model<RouteRule> {

    private static final long serialVersionUID = 1L;

    /**
     * 路由规则编号
     */
    @TableId
    @ApiModelProperty(value="路由规则编号")
    private String routeRuleId;

    /**
     * 路由规则名称
     */
    @ApiModelProperty(value="路由规则名称")
    private String routeRuleName;

    /**
     * 路由组件：HTTP-http/https  EMAIL-邮件  SMS-短信 WPA-微信公众号 WMP-微信小程序
     */
    @ApiModelProperty(value="路由组件：HTTP-http/https  EMAIL-邮件  SMS-短信 WPA-微信公众号 WMP-微信小程序")
    private String routeComponent;

    /**
     * 路由类型：S-静态地址 D-动态地址
     */
    @ApiModelProperty(value="路由类型：S-静态地址 D-动态地址")
    private String routeType;

    /**
     * 路由目标地址，静态路由时必输
     */
    @ApiModelProperty(value="路由目标地址，静态路由时必输")
    private String routeDestination;

    /**
     * metaData
     */
    @ApiModelProperty(value="metaData")
    private String metaData;

}
