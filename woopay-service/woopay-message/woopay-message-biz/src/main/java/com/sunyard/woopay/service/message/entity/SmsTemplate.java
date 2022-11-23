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
 * 短信模板
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
@Data
@TableName("sms_template")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "短信模板")
public class SmsTemplate extends Model<SmsTemplate> {

    private static final long serialVersionUID = 1L;

    /**
     * 数据规则编号
     */
    @TableId
    @ApiModelProperty(value="数据规则编号")
    private String templateId;

    /**
     * 数据规则名称
     */
    @ApiModelProperty(value="数据规则名称")
    private String templateName;

    /**
     * 数据类型:0-JSON 1-String
     */
    @ApiModelProperty(value="数据类型:0-JSON 1-String")
    private String templateContent;

    /**
     * 自定义数据
     */
    @ApiModelProperty(value="自定义数据")
    private String metaData;

}
