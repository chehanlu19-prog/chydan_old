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
 * 签名规则
 *
 * @author pigx code generator
 * @date 2022-01-10 08:59:58
 */
@Data
@TableName("sign_rule")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "签名规则")
public class SignRule extends Model<SignRule> {

    private static final long serialVersionUID = 1L;

    /**
     * 签名规则编号
     */
    @TableId
    @ApiModelProperty(value="签名规则编号")
    private String signRuleId;

    /**
     * 签名规则名称
     */
    @ApiModelProperty(value="签名规则名称")
    private String signRuleName;

    /**
     * 签名类型： 1-MD5无密钥 2-MD5有密钥 3-RSA
     */
    @ApiModelProperty(value="签名类型：1-MD5无密钥 2-MD5有密钥 3-RSA")
    private String signType;

    /**
     * 排序规则： 0-key1=value1&key2=value2...  1-value1value2...
     */
    @ApiModelProperty(value="排序规则： 0-key1=value1&key2=value2...  1-value1value2...")
    private String orderRule;

    /**
     * 传输签名使用的字段名，默认为sign
     */
    @ApiModelProperty(value="传输签名使用的字段名，默认为sign")
    private String signColumn;

    /**
     * 当密钥值需要放入签名串中使用时，需要指定字段key
     */
    @ApiModelProperty(value="当密钥值需要放入签名串中使用时，需要指定字段key")
    private String signKey;

	/**
	 * 签名规则：0-请求参数和响应参数都不签名 1-对请求和响应参数都签名 2-只对请求参数签名  3-只对响应参数签名
	 */
	@ApiModelProperty(value="签名规则：0-请求参数和响应参数都不签名 1-对请求和响应参数都签名 2-只对请求参数签名  3-只对响应参数签名")
	private String signRule;

    /**
     * 自定义字段
     */
    @ApiModelProperty(value="自定义字段")
    private String metaData;

}
