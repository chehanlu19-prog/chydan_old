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

package com.sunyard.woopay.credit.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 订阅信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:13
 */
@Data
@TableName("cr_subscribe_reg_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "订阅信息表")
public class CrSubscribeRegInfo extends Model<CrSubscribeRegInfo> {
private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String id;
    /**
     * 订阅类型
     */
    @ApiModelProperty(value="订阅类型")
    private String subscribeType;
    /**
     * 用户编号
     */
    @ApiModelProperty(value="用户编号")
    private String customerId;
	@ApiModelProperty(value="appid")
    private String appid;
	@ApiModelProperty(value="openid")
    private String openid;
    /**
     * 凭证秘钥
     */
    @ApiModelProperty(value="凭证秘钥")
    private String secret;
    /**
     * 模板id
     */
    @ApiModelProperty(value="模板id")
    private String templateId;
    /**
     * 订阅状态
     */
    @ApiModelProperty(value="订阅状态")
    private String operationType;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;
    }
