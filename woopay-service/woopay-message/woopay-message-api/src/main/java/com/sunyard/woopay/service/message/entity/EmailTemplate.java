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

/**
 * 邮件模板
 *
 * @author pigx code generator
 * @date 2022-03-01 08:59:58
 */
@Data
@TableName("email_template")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "邮件模板")
public class EmailTemplate extends Model<EmailTemplate> {

    private static final long serialVersionUID = 1L;

    /**
     * 邮件模板编号
     */
    @TableId
    @ApiModelProperty(value="邮件模板编号")
    private String emailTemplateId;

    /**
     * 邮件模板名称
     */
    @ApiModelProperty(value="邮件模板名称")
    private String emailTemplateName;

    /**
     * 邮件主题
     */
    @ApiModelProperty(value="邮件主题")
    private String subject;

	/**
	 * 邮件功能类型 1-常规通知 2-异常通知
	 */
	@ApiModelProperty(value="邮件功能类型 1-常规通知 2-异常通知")
	private String functionType;

	/**
	 * 邮件功能描述
	 */
	@ApiModelProperty(value="邮件功能描述")
	private String functionDescript;

	/**
	 * 邮件文本内容(属性字段用$字段名$)包裹
	 */
	@ApiModelProperty(value="邮件文本内容(属性字段用$字段名$)包裹")
	private String emailTemplateContent;


}
