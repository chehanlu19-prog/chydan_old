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

package com.sunyard.woopay.service.order.po;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 担保交易确认流水表
 *
 * @author diao.w
 * @date 2021-04-30 11:21:11
 */
@Data
@TableName("guarantee_confirm_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "担保交易确认流水表")
public class GuaranteeConfirmLog extends Model<GuaranteeConfirmLog> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String id;
    /**
     * 确认结算请求流水号
     */
    @ApiModelProperty(value="确认结算请求流水号")
    private String reqConfirmId;
    /**
     * 确认结算流水号
     */
    @ApiModelProperty(value="确认结算流水号")
    private String confirmId;
    /**
     * 系统编号
     */
    @ApiModelProperty(value="系统编号")
    private String bizSysId;
    /**
     * 收款方用户号（二级商户号）
     */
    @ApiModelProperty(value="收款方用户号（二级商户号）")
    private String sellerId;
    /**
     * 主单请求订单号
     */
    @ApiModelProperty(value="主单请求订单号")
    private String reqOrdId;
    /**
     * 商户请求订单号
     */
    @ApiModelProperty(value="商户请求订单号")
    private String mchOrdId;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createTime;
    /**
     * 修改时间
     */
    @ApiModelProperty(value="修改时间")
    private LocalDateTime updateTime;
    /**
     * 确认收货金额
     */
    @ApiModelProperty(value="确认收货金额")
    private BigDecimal amount;
    /**
     * 记账状态
     */
    @ApiModelProperty(value="记账状态")
    private String acctStatus;
    }
