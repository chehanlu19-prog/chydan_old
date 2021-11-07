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
 * 消息事件基础参数
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:48
 */
@Data
@TableName("message_event_basic_param")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "消息事件基础参数")
public class MessageEventBasicParam extends Model<MessageEventBasicParam> {
private static final long serialVersionUID = 1L;

    /**
     * 基础参数编号
     */
    @TableId
    @ApiModelProperty(value="基础参数编号")
    private String basicParamId;
    /**
     * 基础参数名称
     */
    @ApiModelProperty(value="基础参数名称")
    private String basicParamName;
    /**
     * 重试规则:N-不重试 A-固定间隔重试(指定重试次数上限及固定间隔时间) B-指定间隔重试(重试规则1,2,6,12,30) C-设置间隔公式(重试规则2^x*n, x为重试次数, n为间隔时间)
     */
    @ApiModelProperty(value="重试规则:N-不重试 A-固定间隔重试(指定重试次数上限及固定间隔时间) B-指定间隔重试(重试规则1,2,6,12,30) C-设置间隔公式(重试规则2^x*n, x为重试次数, n为间隔时间)")
    private String isRetry;
    /**
     * 重试次数上限
     */
    @ApiModelProperty(value="重试次数上限")
    private Integer retryUpperLimit;
    /**
     * 重试规则
     */
    @ApiModelProperty(value="重试规则")
    private String retryRule;
    /**
     * 是否等待应答: 1-等待 0-不等待
     */
    @ApiModelProperty(value="是否等待应答: 1-等待 0-不等待")
    private Integer waitResponse;
    /**
     * 是否通知内部业务系统:1-是 0-否
     */
    @ApiModelProperty(value="是否通知内部业务系统:1-是 0-否")
    private Integer isNotify;
    /**
     * 通知地址,条件选输,is_notify为true时必输,仅支持http
     */
    @ApiModelProperty(value="通知地址,条件选输,is_notify为true时必输,仅支持http")
    private String nofityUrl;
    /**
     * 自定义数据
     */
    @ApiModelProperty(value="自定义数据")
    private String metaData;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updateTime;
    }
