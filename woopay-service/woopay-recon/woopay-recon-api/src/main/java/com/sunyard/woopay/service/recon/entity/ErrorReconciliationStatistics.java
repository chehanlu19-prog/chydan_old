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
 * 差错对账统计
 *
 * @author wd
 * @date 2021-05-26 10:39:46
 */
@Data
@TableName("error_reconciliation_statistics")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "差错对账统计")
public class ErrorReconciliationStatistics extends Model<ErrorReconciliationStatistics> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String id;
    /**
     * 事件id
     */
    @ApiModelProperty(value="事件id")
    private String eventId;
    /**
     * 流程id
     */
    @ApiModelProperty(value="流程id")
    private String processId;
    /**
     * 对账日期
     */
    @ApiModelProperty(value="对账日期")
    private String boaDate;
    /**
     * 支付差错对账总笔数
     */
    @ApiModelProperty(value="支付差错对账总笔数")
    private Integer payErrorBoaCnt;
    /**
     * 支付差错对账总金额
     */
    @ApiModelProperty(value="支付差错对账总金额")
    private BigDecimal payErrorBoaAmt;
    /**
     * 退款差错对账总笔数
     */
    @ApiModelProperty(value="退款差错对账总笔数")
    private Integer refErrorBoaCnt;
    /**
     * 退款差错对账总金额
     */
    @ApiModelProperty(value="退款差错对账总金额")
    private BigDecimal refErrorBoaAmt;
    /**
     * 统计时间
     */
    @ApiModelProperty(value="统计时间")
    private LocalDateTime statisticsTime;

    private String bizSysId;
    }
