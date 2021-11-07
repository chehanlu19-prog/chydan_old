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
 * 网关业务配置管理表
 *
 * @author pigx code generator
 * @date 2021-01-14 16:33:43
 */
@Data
@TableName("biz_sys_mch_gate_conf")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "网关业务配置管理表")
public class BizSysMchGateConf extends Model<BizSysMchGateConf> {
private static final long serialVersionUID = 1L;

    /**
     * 
     */
    @TableId
    @ApiModelProperty(value="")
    private String id;
    /**
     * 业务系统编号
     */
    @ApiModelProperty(value="业务系统编号")
    private String bizSysId;
    /**
     * 业务类型：A-扫码支付 B-快捷支付
     */
    @ApiModelProperty(value="业务类型：A-扫码支付 B-快捷支付")
    private String bizType;

    @ApiModelProperty(value="应用类型")
    private String appType;
    /**
     * 网关银行编号
     */
    @ApiModelProperty(value="网关银行编号")
    private String gateBankId;
    /**
     * 路由编号
     */
    @ApiModelProperty(value="路由编号")
    private String routeId;

    /**
     * 账户路由编号
     */
    @ApiModelProperty(value = "账户路由编号")
    private String accountRouteId;

    /**
     * 状态：N-正常 C-关闭
     */
    @ApiModelProperty(value="状态：N-正常 C-关闭")
    private String status;
    /**
     * 业务费率
     */
    @ApiModelProperty(value="业务费率")
    private String rate;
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
