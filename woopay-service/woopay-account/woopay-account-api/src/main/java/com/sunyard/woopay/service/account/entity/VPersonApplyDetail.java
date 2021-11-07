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

package com.sunyard.woopay.service.account.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 个人进件申请明细表
 *
 * @author hwx
 * @date 2021-03-18 10:50:28
 */
@Data
@TableName("v_person_apply_detail")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "个人进件申请明细表")
public class VPersonApplyDetail extends Model<VPersonApplyDetail> {
private static final long serialVersionUID = 1L;

    /**
     * 唯一主键
     */
    @TableId
    @ApiModelProperty(value="唯一主键")
    private String id;
    /**
     * 申请id
     */
    @ApiModelProperty(value="申请id")
    private String applyId;
    /**
     * 证件信息
     */
    @ApiModelProperty(value="证件信息")
    private String idCard;
    /**
     * 手机号码
     */
    @ApiModelProperty(value="手机号码")
    private String mobileNumber;
    /**
     * 绑定账户信息
     */
    @ApiModelProperty(value="绑定账户信息")
    private Object settleAcct;
    /**
     * 短信验证码
     */
    @ApiModelProperty(value="短信验证码")
    private String smsCode;
    /**
     * 交易授权码
     */
    @ApiModelProperty(value="交易授权码")
    private String password;
    /**
     * 自定义参数
     */
    @ApiModelProperty(value="自定义参数")
    private Object metadata;
    }
