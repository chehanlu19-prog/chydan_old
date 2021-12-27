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
import com.sunyard.woopay.common.core.annotation.MaxLength;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户授信信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:07
 */
@Data
@TableName("cr_user_credit_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "用户授信信息表")
public class CrUserCreditInfo extends Model<CrUserCreditInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String userCreditId;
    /**
     * 类型
     */
    @ApiModelProperty(value="类型 C-客户 M-商户")
    private String type;
    /**
     * 客户号
     */
    @ApiModelProperty(value="客户号")
    private String customerId;
    /**
     * 客户名
     */
    @ApiModelProperty(value="客户名")
    private String customerName;
    /**
     * 商户编号
     */
    @ApiModelProperty(value="商户编号")
    private String merchantId;
    /**
     * 商户名称
     */
    @ApiModelProperty(value="商户名称")
    private String merchantName;
    /**
     * 资方编号
     */
    @ApiModelProperty(value="资方编号")
    private String funderId;
    /**
     * 资方名称
     */
    @ApiModelProperty(value="资方名称")
    private String funderName;
    /**
     * 支付场景
     */
    @ApiModelProperty(value="支付场景")
    private String payScenes;
    /**
     * 业务渠道
     */
    @ApiModelProperty(value="业务渠道")
    private String bizChannel;
    /**
     * 默认授信额度
     */
    @ApiModelProperty(value="默认授信额度")
    private BigDecimal defaultQuota;
    /**
     * 指定授信额度
     */
    @ApiModelProperty(value="指定授信额度")
	@MaxLength(14)
    private BigDecimal specifyQuota;
    /**
     * 可用额度
     */
    @ApiModelProperty(value="可用额度")
	@MaxLength(14)
    private BigDecimal usableQuota;
    /**
     * 冻结额度
     */
    @ApiModelProperty(value="冻结额度")
	@MaxLength(14)
    private BigDecimal freezeQuota;
    /**
     * 可透支额度
     */
    @ApiModelProperty(value="可透支额度")
	@MaxLength(14)
    private BigDecimal overQuota;
    /**
     * 授信时间
     */
    @ApiModelProperty(value="授信时间")
    private LocalDateTime creditTime;
    /**
     * 授信状态
     */
    @ApiModelProperty(value="授信状态")
    private String creditStatus;
    /**
     * 状态
     */
    @ApiModelProperty(value="状态")
    private String status;
    /**
     * 生效时间
     */
    @ApiModelProperty(value="生效时间")
    private LocalDateTime effectTime;
    /**
     * 失效时间
     */
    @ApiModelProperty(value="失效时间")
    private LocalDateTime invalidTime;
    /**
     * 顺序号
     */
    @ApiModelProperty(value="顺序号")
    private String seqNo;
    /**
     * 拓展字段
     */
    @ApiModelProperty(value="拓展字段")
    private Object extendField;
    /**
     * 星级
     */
    @ApiModelProperty(value="星级")
    private String starLevel;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;
    /**
     * 修改时间
     */
    @ApiModelProperty(value="修改时间")
    private LocalDateTime updatedTime;
    /**
     * 删除标记
     */
    @ApiModelProperty(value="删除标记")
    private String deletedFlag;
    }
