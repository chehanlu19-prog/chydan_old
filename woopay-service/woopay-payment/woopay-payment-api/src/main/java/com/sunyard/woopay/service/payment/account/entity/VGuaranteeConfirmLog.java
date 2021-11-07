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

package com.sunyard.woopay.service.payment.account.entity;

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
 * 担保确认流水表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:05
 */
@Data
@TableName("v_guarantee_confirm_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "担保确认流水表")
public class VGuaranteeConfirmLog extends Model<VGuaranteeConfirmLog> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String confirmId;
    /**
     * 请求订单号
     */
    @ApiModelProperty(value="请求订单号")
    private String reqConfirmId;
    /**
     * 确认单号
     */
    @ApiModelProperty(value="确认单号")
    private String confirmOrderId;
    /**
     * 业务系统编号
     */
    @ApiModelProperty(value="业务系统编号")
    private String bizSysId;
    /**
     * 用户号
     */
    @ApiModelProperty(value="用户号")
    private String bizUsrId;
    /**
     * 确认金额
     */
    @ApiModelProperty(value="确认金额")
    private BigDecimal amount;
    /**
     * 分账信息
     */
    @ApiModelProperty(value="分账信息")
    private Object transferParams;
    /**
     * 扩展字段
     */
    @ApiModelProperty(value="扩展字段")
    private Object extra;
    /**
     * 状态
     */
    @ApiModelProperty(value="状态")
    private String status;
    /**
     * 返回数据
     */
    @ApiModelProperty(value="返回数据")
    private Object refBackData;
    /**
     * 返回订单号
     */
    @ApiModelProperty(value="返回订单号")
    private String refBackId;
    /**
     * 错误码
     */
    @ApiModelProperty(value="错误码")
    private String errCode;
    /**
     * 错误信息
     */
    @ApiModelProperty(value="错误信息")
    private String errMessage;
    /**
     * 自定义参数
     */
    @ApiModelProperty(value="自定义参数")
    private Object metadata;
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
    /**
     * 记账日期（yyyyMMdd）
     */
    @ApiModelProperty(value="记账日期（yyyyMMdd）")
    private String[] acctDate;
}
