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
 * 邮件通知人员配置表
 *
 * @author pigx code generator
 * @date 2022-03-01 08:59:58
 */
@Data
@TableName("user_email_template_conf")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "邮件通知人员配置表")
public class UserEmailTemplateConf extends Model<UserEmailTemplateConf> {

    private static final long serialVersionUID = 1L;

    /**
     * 邮件模板编号
     */
    @TableId
    @ApiModelProperty(value="邮件模板编号")
    private String emailTemplateId;

    /**
     * 用户编号
     */
    @ApiModelProperty(value="用户编号")
    private String userId;

    /**
     * 用户类型 1-收件人 2-抄送人
     */
    @ApiModelProperty(value="用户类型 1-收件人 2-抄送人")
    private String userType;



}
