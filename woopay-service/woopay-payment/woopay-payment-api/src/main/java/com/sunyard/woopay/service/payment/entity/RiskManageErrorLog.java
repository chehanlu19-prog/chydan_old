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
 * 风控异常交易记录表
 *
 * @author pigx code generator
 * @date 2021-07-26 10:07:36
 */
@Data
@TableName("risk_manage_error_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "风控异常交易记录表")
public class RiskManageErrorLog extends Model<RiskManageErrorLog> {
private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId
    @ApiModelProperty(value="主键id")
    private String id;
    /**
     * 风控类型（例如：黑名单）
     */
    @ApiModelProperty(value="风控类型（例如：黑名单）")
    private String riskManageType;
    /**
     * 系统编号
     */
    @ApiModelProperty(value="系统编号")
    private String bizSysId;
    /**
     * 用户编号
     */
    @ApiModelProperty(value="用户编号")
    private String bizUsrId;
    /**
     * 交易类型
     */
    @ApiModelProperty(value="交易类型")
    private String transType;
    /**
     * 交易时间
     */
    @ApiModelProperty(value="交易时间")
    private LocalDateTime transTime;
    /**
     * 交易请求报文参数内容
     */
    @ApiModelProperty(value="交易请求报文参数内容")
    private Object reqParams;
    /**
     * 交易响应结果报文内容
     */
    @ApiModelProperty(value="交易响应结果报文内容")
    private Object   respParams;
    }
