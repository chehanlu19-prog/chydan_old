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

package com.sunyard.woopay.credit.entity;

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
 * 商户基本信息表
 *
 * @author pigx code generator
 * @date 2021-11-11 09:00:55
 */
@Data
@TableName("merchant_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商户基本信息表")
public class MerchantInfo extends Model<MerchantInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private Integer merchantId;
    /**
     * 商户号
     */
    @ApiModelProperty(value="商户号")
    private Integer merchantNo;
    /**
     * 商户名称
     */
    @ApiModelProperty(value="商户名称")
    private String merchantName;
    /**
     * 所属行业
     */
    @ApiModelProperty(value="所属行业")
    private String merchantCategory;
    /**
     * 统一社会信用代码/注册号
     */
    @ApiModelProperty(value="统一社会信用代码/注册号")
    private String merchantUscc;
    /**
     * 商户注册地址
     */
    @ApiModelProperty(value="商户注册地址")
    private String merchantRegisterAddress;
    /**
     * 商户成立时间
     */
    @ApiModelProperty(value="商户成立时间")
    private LocalDateTime merchantEstablishDate;
    /**
     * 商户联系地址
     */
    @ApiModelProperty(value="商户联系地址")
    private String merchantContactAddress;
    /**
     * 商户计费模版
     */
    @ApiModelProperty(value="商户计费模版")
    private String feeNumber;
    /**
     * 注册信息
     */
    @ApiModelProperty(value="注册信息")
    private Object registerInfo;
    /**
     * 网络信息
     */
    @ApiModelProperty(value="网络信息")
    private Object networkInfo;
    /**
     * 客服信息
     */
    @ApiModelProperty(value="客服信息")
    private Object serviceInfo;
    /**
     * 业务信息
     */
    @ApiModelProperty(value="业务信息")
    private Object businessInfo;
    /**
     * 个体经营户信息
     */
    @ApiModelProperty(value="个体经营户信息")
    private Object individualInfo;
    /**
     * 补充文字说明
     */
    @ApiModelProperty(value="补充文字说明")
    private String additionDesc;
    /**
     * 交易授权码
     */
    @ApiModelProperty(value="交易授权码")
    private String password;
    /**
     * 商户状态
     */
    @ApiModelProperty(value="商户状态")
    private String merchantStatus;
    /**
     * 实名状态
     */
    @ApiModelProperty(value="实名状态")
    private String verifiedStatus;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime crtTime;
    /**
     * 修改时间
     */
    @ApiModelProperty(value="修改时间")
    private LocalDateTime updTime;
    }
