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
 * 消息事件加密参数
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:48
 */
@Data
@TableName("message_event_encrypt_param")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "消息事件加密参数")
public class MessageEventEncryptParam extends Model<MessageEventEncryptParam> {
private static final long serialVersionUID = 1L;

    /**
     * 加密参数编号
     */
    @TableId
    @ApiModelProperty(value="加密参数编号")
    private String encryptParamId;
    /**
     * 加密参数名称
     */
    @ApiModelProperty(value="加密参数名称")
    private String encryptParamName;
    /**
     * 加密方式:0-不加密 1-加密
     */
    @ApiModelProperty(value="加密方式:0-不加密 1-加密")
    private Integer encryptType;
    /**
     * 加密地址,条件选输, 仅支持http
     */
    @ApiModelProperty(value="加密地址,条件选输, 仅支持http")
    private String encryptUrl;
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
