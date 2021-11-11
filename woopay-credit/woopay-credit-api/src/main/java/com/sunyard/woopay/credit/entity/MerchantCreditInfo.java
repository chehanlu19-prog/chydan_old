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
 * 商户授信信息表
 *
 * @author pigx code generator
 * @date 2021-11-11 09:01:11
 */
@Data
@TableName("merchant_credit_info")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商户授信信息表")
public class MerchantCreditInfo extends Model<MerchantCreditInfo> {
private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String merchantCreditId;
    /**
     * 商户号
     */
    @ApiModelProperty(value="商户号")
    private String merchantNo;
    /**
     * 资金方系统编号
     */
    @ApiModelProperty(value="资金方系统编号")
    private String funderSysNo;
    /**
     * 支付类型
     */
    @ApiModelProperty(value="支付类型")
    private String payType;
    /**
     * 总额度
     */
    @ApiModelProperty(value="总额度")
    private String initialQuota;
    /**
     * 当前额度
     */
    @ApiModelProperty(value="当前额度")
    private String currentQuota;
    /**
     * 冻结额度
     */
    @ApiModelProperty(value="冻结额度")
    private String freezeQuota;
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
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private String status;
    /**
     * 修改时间
     */
    @ApiModelProperty(value="修改时间")
    private LocalDateTime crtTime;
    /**
     * 
     */
    @ApiModelProperty(value="")
    private LocalDateTime updTime;
    }
