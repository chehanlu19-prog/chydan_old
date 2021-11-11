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
 * 商户收款规则表
 *
 * @author pigx code generator
 * @date 2021-11-11 09:02:27
 */
@Data
@TableName("merchant_recv_rule")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商户收款规则表")
public class MerchantRecvRule extends Model<MerchantRecvRule> {
private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private String merchantAcctId;
    /**
     * 商户号
     */
    @ApiModelProperty(value="商户号")
    private String merchantNo;
    /**
     * 账户系统编号
     */
    @ApiModelProperty(value="账户系统编号")
    private String acctSysNo;
    /**
     * 资金方系统编号
     */
    @ApiModelProperty(value="资金方系统编号")
    private String funderSysNo;
    /**
     * 是否指定当前规则
     */
    @ApiModelProperty(value="是否指定当前规则")
    private String isRecvCurrentRule;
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
