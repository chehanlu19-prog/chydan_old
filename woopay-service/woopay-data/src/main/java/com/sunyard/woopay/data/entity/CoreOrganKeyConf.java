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

package com.sunyard.woopay.data.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 机构密钥配置表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:47
 */
@Data
@TableName("core_organ_key_conf")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "机构密钥配置表")
public class CoreOrganKeyConf extends Model<CoreOrganKeyConf> {
private static final long serialVersionUID = 1L;

    /**
     * 配置编号
     */
    @TableId
    @ApiModelProperty(value="配置编号")
    private String confId;
    /**
     * 机构类型
     */
    @ApiModelProperty(value="机构类型 M-商户 P-平台 F-资方")
    private String organType;
    /**
     * 机构编号
     */
    @ApiModelProperty(value="机构编号")
    private String organId;
    /**
     * 加密方式
     */
    @ApiModelProperty(value="加密方式 0-不加密 1-MD5")
    private String encryptType;
    /**
     * 签名类型
     */
    @ApiModelProperty(value="签名类型 RSA/MD5/NA")
    private String signType;
    /**
     * 机构密钥
     */
    @ApiModelProperty(value="机构密钥")
    private Object organKey;
    /**
     * 系统密钥
     */
    @ApiModelProperty(value="系统密钥")
    private Object sysKey;
	/**
	 * 签名规则
	 */
	@ApiModelProperty(value="签名规则")
	private String signRule;
    /**
     * 扩展参数
     */
    @ApiModelProperty(value="扩展参数")
    private Object extParam;
    /**
     * 描述
     */
    @ApiModelProperty(value="描述")
	@MaxLength(128)
    private String description;
    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人")
    private String createdUserId;
    /**
     * 最后更新人
     */
    @ApiModelProperty(value="最后更新人")
    private String updatedUserId;
    /**
     * 删除标记
     */
    @ApiModelProperty(value="删除标记 0-未删除 1-删除")
    private String deletedFlag;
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


    private String versionType;

    }
