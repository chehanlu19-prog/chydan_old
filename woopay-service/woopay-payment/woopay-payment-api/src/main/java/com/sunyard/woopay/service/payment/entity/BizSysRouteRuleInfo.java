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

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 业务系统路由规则信息表
 *
 * @author pigx code generator
 * @date 2020-12-18 15:46:58
 */
@Data
@TableName("biz_sys_route_rule_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "业务系统路由规则信息表")
public class BizSysRouteRuleInfo extends Model<BizSysRouteRuleInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 
     */
    @TableId
    @ApiModelProperty(value="")
    private String id;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private String bizSysId;
    /**
     * 路由编号
     */
    @ApiModelProperty(value="路由编号")
    private String routeId;
    /**
     * 路由规则编号
     */
    @ApiModelProperty(value="路由规则编号")
    private String routeRuleId;
    /**
     * 网关银行编号
     */
    @ApiModelProperty(value="网关银行编号")
    private String gateBankId;
    /**
     * 网关渠道编号
     */
    @ApiModelProperty(value="网关渠道编号")
    private String gateChnId;
    /**
     * 优先级
     */
    @ApiModelProperty(value="优先级")
    private String priority;
    /**
     * 时间范围
     */
    @ApiModelProperty(value="时间范围")
    private String timeScope;
    /**
     * 金额下限
     */
    @ApiModelProperty(value="金额下限")
    private BigDecimal minAmt;
    /**
     * 金额上限
     */
    @ApiModelProperty(value="金额上限")
    private BigDecimal maxAmt;
    /**
     * 执行概率
     */
    @ApiModelProperty(value="执行概率")
    private Double probability;
    /**
     * 
     */
    @ApiModelProperty(value="")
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
