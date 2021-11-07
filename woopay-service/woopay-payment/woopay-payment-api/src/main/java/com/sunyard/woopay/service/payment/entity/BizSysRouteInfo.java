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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 业务系统路由信息表
 *
 * @author pigx code generator
 * @date 2020-12-18 15:46:58
 */
@Data
@TableName("biz_sys_route_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "业务系统路由信息表")
public class BizSysRouteInfo extends Model<BizSysRouteInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 
     */
    @TableId(value = "id", type = IdType.INPUT)
    @ApiModelProperty(value="主键")
    private String id;
    /**
     * 
     */
    @ApiModelProperty(value="业务系统")
    private String bizSysId;
    /**
     * 路由编号
     */
    @ApiModelProperty(value="路由编号")
    private String routeId;
    /**
     * 路由名称
     */
    @ApiModelProperty(value="路由名称")
    private String routeName;
    /**
     * 业务类型
     */
    @ApiModelProperty(value="业务类型")
    private String bizType;
    /**
     * 
     */
    @ApiModelProperty(value="状态")
    private String status;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private LocalDateTime crtTime;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private LocalDateTime updTime;
    }
