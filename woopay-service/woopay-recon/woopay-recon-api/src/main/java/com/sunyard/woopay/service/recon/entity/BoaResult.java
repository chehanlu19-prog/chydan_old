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
 * 对账结果汇总表
 *
 * @author daoq.c
 * @date 2021-05-20 16:06:58
 */
@Data
@TableName("boa_result")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账结果汇总表")
public class BoaResult extends Model<BoaResult> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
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
     * 对账日期（yyyyMMdd）
     */
    @ApiModelProperty(value="对账日期（yyyyMMdd）")
    private String boaDate;
    /**
     * 支付对账总金额
     */
    @ApiModelProperty(value="支付对账总金额")
    private BigDecimal payTotalAmount;
    /**
     * 支付对账总笔数
     */
    @ApiModelProperty(value="支付对账总笔数")
    private Integer payTotalCount;
    /**
     * 退款对账总金额
     */
    @ApiModelProperty(value="退款对账总金额")
    private BigDecimal refundTotalAmount;
    /**
     * 退款对账总笔数
     */
    @ApiModelProperty(value="退款对账总笔数")
    private Integer refundTotalCount;

    /**
     * 自定义参数（JSON）
     */
    @ApiModelProperty(value="自定义参数（JSON）")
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

    @TableField(exist = false)
    private String bizSysId;
    }
