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
 * 支付渠道配置表
 *
 * @author pigx code generator
 * @date 2021-01-13 09:16:01
 */
@Data
@TableName("biz_sys_mch_channel_conf")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "支付渠道配置表")
public class BizSysMchChannelConf extends Model<BizSysMchChannelConf> {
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
     * 
     */
    @ApiModelProperty(value="")
    private String gateChnId;
    /**
     * 支付渠道名称
     */
    @ApiModelProperty(value="支付渠道名称")
    private String gateChnName;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private String mchId;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private String appId;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private String params;
    /**
     * 费率
     */
    @ApiModelProperty(value="费率")
    private String costRate;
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
