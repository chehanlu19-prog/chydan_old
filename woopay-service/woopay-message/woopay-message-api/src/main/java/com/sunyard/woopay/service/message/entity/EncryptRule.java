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
 * 加密规则
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
@Data
@TableName("encrypt_rule")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "加密规则")
public class EncryptRule extends Model<EncryptRule> {

    private static final long serialVersionUID = 1L;

    /**
     * 加密规则编号
     */
    @TableId
    @ApiModelProperty(value="加密规则编号")
    private String encryptRuleId;

    /**
     * encryptRuleName
     */
    @ApiModelProperty(value="encryptRuleName")
    private String encryptRuleName;

    /**
     * 加密类型：0-无加密 1-BASE64 2-AES 3-RSA
     */
    @ApiModelProperty(value="加密类型：0-无加密 1-BASE64 2-AES 3-RSA")
    private String encryptType;

    /**
     * 加密的字段名，数据格式为JSON时，必须指定
     */
    @ApiModelProperty(value="加密的字段名，数据格式为JSON时，必须指定")
    private String encryptColumn;

	/**
	 * 解密的字段名，数据格式为JSON时，必须指定
	 */
	@ApiModelProperty(value="解密的字段名，数据格式为JSON时，必须指定")
	private String decryptColumn;

    /**
     * 自定义数据
     */
    @ApiModelProperty(value="自定义数据")
    private String metaData;

}
