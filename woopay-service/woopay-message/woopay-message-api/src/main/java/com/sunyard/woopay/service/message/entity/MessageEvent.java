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
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 消息事件
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
@Data
@TableName("message_event")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "消息事件")
public class MessageEvent extends Model<MessageEvent> {

    private static final long serialVersionUID = 1L;

    /**
     * 事件编号
     */
    @TableId
    @ApiModelProperty(value="事件编号")
    private String eventId;

    /**
     * 事件名称
     */
    @ApiModelProperty(value="事件名称")
    private String eventName;

    /**
     * 事件描述
     */
    @ApiModelProperty(value="事件描述")
    private String eventDescription;

    /**
     * 加密规则编号
     */
    @ApiModelProperty(value="加密规则编号")
    private String encryptRuleId;

    /**
     * 签名规则编号
     */
    @ApiModelProperty(value="签名规则编号")
    private String signRuleId;

    /**
     * 重试规则编号
     */
    @ApiModelProperty(value="重试规则编号")
    private String retryRuleId;

    /**
     * 数据规则编号
     */
    @ApiModelProperty(value="数据规则编号")
    private String dataRuleId;

    /**
     * 路由规则编号
     */
    @ApiModelProperty(value="路由规则编号")
    private String routeRuleId;

    /**
     * 短信模板编号,发送短信时必输
     */
    @ApiModelProperty(value="短信模板编号,发送短信时必输")
    private String templateId;

	/**
	 * 邮件模板编号,发送邮件时必输
	 */
	@ApiModelProperty(value="邮件模板编号,发送邮件时必输")
	private String emailTemplateId;

    /**
     * 自定义数据
     */
    @ApiModelProperty(value="自定义数据")
    private String metaData;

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

	/**
	 * 加密规则
	 */
	@ApiModelProperty(value = "加密规则")
    private EncryptRule encryptRule;

	/**
	 * 签名规则
	 */
	@ApiModelProperty(value = "签名规则")
	private SignRule signRule;

	/**
	 * 重试规则
	 */
	@ApiModelProperty(value = "重试规则")
	private RetryRule retryRule;

	/**
	 * 数据规则
	 */
	@ApiModelProperty(value = "数据规则")
	private DataRule dataRule;

	/**
	 * 路由规则
	 */
	@ApiModelProperty(value = "路由规则")
	private RouteRule routeRule;

	/**
	 * 短信模板
	 */
	@ApiModelProperty(value = "短信模板")
	private SmsTemplate smsTemplate;

	/**
	 * 邮件模板
	 */
	@ApiModelProperty(value = "邮件模板")
	private EmailTemplate emailTemplate;


}
