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
 * 商户证件信息表
 *
 * @author pigx code generator
 * @date 2021-11-11 09:01:07
 */
@Data
@TableName("merchant_cert_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商户证件信息表")
public class MerchantCertInfo extends Model<MerchantCertInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String merchantCertId;
    /**
     * 商户号
     */
    @ApiModelProperty(value="商户号")
    private String merchantNo;
    /**
     * 证件类型
     */
    @ApiModelProperty(value="证件类型")
    private String idType;
    /**
     * 证件号码
     */
    @ApiModelProperty(value="证件号码")
    private String idNo;
    /**
     * 证件有效期起
     */
    @ApiModelProperty(value="证件有效期起")
    private LocalDateTime idStartDate;
    /**
     * 证件有效期止
     */
    @ApiModelProperty(value="证件有效期止")
    private LocalDateTime idEndDate;
    /**
     * 其他文字内容
     */
    @ApiModelProperty(value="其他文字内容")
    private Object otherContent;
    /**
     * 关联的文件编号
     */
    @ApiModelProperty(value="关联的文件编号")
    private String associateFileNo;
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
