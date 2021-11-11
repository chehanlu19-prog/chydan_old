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

import javax.jws.Oneway;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商户进件申请表
 *
 * @author pigx code generator
 * @date 2021-11-11 09:07:32
 */
@Data
@TableName("merchant_apply")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商户进件申请表")
public class MerchantApply extends Model<MerchantApply> {
private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String merchantApplyId;
    /**
     * 进件请求编号
     */
    @ApiModelProperty(value="进件请求编号")
    private String reqApplyId;
    /**
     * 商户号
     */
    @ApiModelProperty(value="商户号")
    private String merchantNo;
    /**
     * 商户名称
     */
    @ApiModelProperty(value="商户名称")
    private String merchantName;
    /**
     * 资金方系统编号
     */
    @ApiModelProperty(value="资金方系统编号")
    private String funderSysNo;
    /**
     * 账户系统编号
     */
    @ApiModelProperty(value="账户系统编号")
    private String acctSysNo;
    /**
     * 账户信息
     */
    @ApiModelProperty(value="账户信息")
    private Object acctInfo;
    /**
     * 签约信息
     */
    @ApiModelProperty(value="签约信息")
    private Object signInfo;
    /**
     * 申请状态
     */
    @ApiModelProperty(value="申请状态")
    private String applyStatus;
    /**
     * 申请时间
     */
    @ApiModelProperty(value="申请时间")
    private LocalDateTime applyTime;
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
