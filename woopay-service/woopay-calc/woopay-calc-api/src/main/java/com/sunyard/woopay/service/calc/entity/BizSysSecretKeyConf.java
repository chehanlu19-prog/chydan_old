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

package com.sunyard.woopay.service.calc.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 业务系统证书密钥配置表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:35
 */
@Data
@TableName("biz_sys_secret_key_conf")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "业务系统证书密钥配置表")
public class BizSysSecretKeyConf extends Model<BizSysSecretKeyConf> {
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @TableId
    @ApiModelProperty(value = "")
    private String id;
    /**
     * 业务系统编号
     */
    @ApiModelProperty(value = "业务系统编号")
    private String bizSysId;
    /**
     * 签名方式:A-RSA B-RSA2 C-MD5
     */
    @ApiModelProperty(value = "签名方式:A-RSA B-RSA2 C-MD5")
    private String signType;
    /**
     * 平台私钥
     */
    @ApiModelProperty(value = "平台私钥")
    private String ourPriKey;
    /**
     * 平台公钥
     */
    @ApiModelProperty(value = "平台公钥")
    private String ourPubKey;
    /**
     * 业务私钥
     */
    @ApiModelProperty(value = "业务私钥")
    private String bizPriKey;
    /**
     * 业务公钥
     */
    @ApiModelProperty(value = "业务公钥")
    private String bizPubKey;
    /**
     * 密钥
     */
    @ApiModelProperty(value = "密钥")
    private String encryKey;
    /**
     * 状态：N-正常 C-关闭
     */
    @ApiModelProperty(value = "状态：N-正常 C-关闭")
    private String status;
    /**
     * 说明
     */
    @ApiModelProperty(value = "说明")
    private String description;
    /**
     *
     */
    @ApiModelProperty(value = "")
    private LocalDateTime crtTime;
    /**
     *
     */
    @ApiModelProperty(value = "")
    private LocalDateTime updTime;
}
