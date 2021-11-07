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
 * 业务系统网关银行表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:36
 */
@Data
@TableName("biz_sys_gate_bank_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "业务系统网关银行表")
public class BizSysGateBankInfo extends Model<BizSysGateBankInfo> {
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
     * 网关银行编号
     */
    @ApiModelProperty(value="网关银行编号")
    private String gateBankId;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private String bizType;
    /**
     * 网关银行名称
     */
    @ApiModelProperty(value="网关银行名称")
    private String gateBankName;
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

    @ApiModelProperty(value="备注")
    private String remark;

    @ApiModelProperty(value="支付渠道")
    private String chnType;
    }
