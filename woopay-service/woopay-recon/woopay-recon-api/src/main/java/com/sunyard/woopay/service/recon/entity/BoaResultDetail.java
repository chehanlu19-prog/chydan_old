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

package com.sunyard.woopay.service.recon.entity;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * 对账结果明细表
 *
 * @author daoq.c
 * @date 2021-05-20 16:06:58
 */
@Data
@TableName("boa_result_detail")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账结果明细表")
public class BoaResultDetail extends Model<BoaResultDetail> {
private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId
    @ApiModelProperty(value="主键ID")
    private String id;
    /**
     * 事件编号
     */
    @ApiModelProperty(value="事件编号")
    private String eventId;
    /**
     * 流程编号
     */
    @ApiModelProperty(value="流程编号")
    private String processId;
    /**
     * 订单编号
     */
    @ApiModelProperty(value="订单编号")
    private String orderId;
    /**
     * 订单类型
     */
    @ApiModelProperty(value="订单类型：01-支付 02-退款")
    private String orderType;
    /**
     * 订单金额
     */
    @ApiModelProperty(value="订单金额")
    private BigDecimal orderAmount;
    /**
     * 订单状态
     */
    @ApiModelProperty(value="订单状态")
    private String orderStatus;
    /**
     * 对账日期（yyyyMMdd）
     */
    @ApiModelProperty(value="对账日期（yyyyMMdd）")
    private String boaDate;
    /**
     * 对账状态（0-初始状态 1-对账成功 2-资金不符 3-单边长款 4-单边短款 ）
     */
    @ApiModelProperty(value="对账状态（0-初始状态 1-对账成功 2-资金不符 3-单边长款 4-单边短款 ）")
    private String boaStatus;

    /**
     * 数据所属：A-平台 B-通道
     */
    @ApiModelProperty(value="数据所属（单边账）：A-平台 B-通道")
    private String dataBelong;

    /**
     * 平台订单数据明细（JSON）
     */
    @ApiModelProperty(value="平台订单数据明细（JSON）")
    private Object platOrderData;
    /**
     * 外部账单数据明细（JSON）
     */
    @ApiModelProperty(value="外部账单数据明细（JSON）")
    private Object outOrderData;
    /**
     * 自定义参数
     */
    @ApiModelProperty(value="自定义参数")
    private String metadata;

    /**
     * 是否处理：00-未处理 01-已处理 09-无需处理
     */
    @ApiModelProperty(value="是否处理：00-未处理 01-已处理 09-无需处理")
    private String isHandler;

    /**
     * 处理方式
     */
    @ApiModelProperty(value="处理方式")
    private String handlerDesc;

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

    @TableField(exist = false)
    private String bizSysId;
    }
