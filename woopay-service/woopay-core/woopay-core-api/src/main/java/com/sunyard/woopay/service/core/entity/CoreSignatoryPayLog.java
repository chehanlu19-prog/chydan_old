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

package com.sunyard.woopay.service.core.entity;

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
 * 协议支付协议记录表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:32
 */
@Data
@TableName("core_signatory_pay_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "协议支付协议记录表")
public class CoreSignatoryPayLog extends Model<CoreSignatoryPayLog> {
private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String id;
    /**
     * 客户编号
     */
    @ApiModelProperty(value="客户编号")
    private String customerId;
    /**
     * 通道编号
     */
    @ApiModelProperty(value="通道编号")
    private String galleryId;
    /**
     * 商户编号
     */
    @ApiModelProperty(value="商户编号")
    private String merchantId;
    /**
     * 协议编号
     */
    @ApiModelProperty(value="协议编号")
    private String sgnId;
    /**
     * 协议状态
     */
    @ApiModelProperty(value="协议状态")
    private String sgnStatus;
    /**
     * 协议生效时间
     */
    @ApiModelProperty(value="协议生效时间")
    private LocalDateTime effectTime;
    /**
     * 协议失效时间
     */
    @ApiModelProperty(value="协议失效时间")
    private LocalDateTime invalidTime;
    /**
     * 删除标记
     */
    @ApiModelProperty(value="删除标记")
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
    }
