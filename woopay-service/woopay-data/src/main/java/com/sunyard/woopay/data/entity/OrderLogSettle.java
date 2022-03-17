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

package com.sunyard.woopay.data.entity;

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
 * 结算日志表
 *
 * @author xin.zh
 * @date 2021-12-22 19:21:49
 */
@Data
@TableName("order_log_settle")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "结算日志表")
public class OrderLogSettle extends Model<OrderLogSettle> {

    private static final long serialVersionUID = 1L;

    /**
     * 日志编号
     */
    @TableId
    @ApiModelProperty(value = "日志编号")
    private String logId;

    /**
     * 账单日期：yyyyMMdd
     */
    @ApiModelProperty(value = "账单日期：yyyyMMdd")
    private String billDate;

    /**
     * 机构编号
     */
    @ApiModelProperty(value = "机构编号")
    private String organId;

    /**
     * 应结金额
     */
    @ApiModelProperty(value = "应结金额")
    private BigDecimal shouldSettleAmt;

    /**
     * 实结金额
     */
    @ApiModelProperty(value = "实结金额")
    private BigDecimal actualSettleAmt;

    /**
     * 结算状态：0-待结算 1-结算中 2-已结算 3-结算失败
     */
    @ApiModelProperty(value = "结算状态：0-待结算 1-结算中 2-已结算 3-结算失败")
    private String settleStatus;

    /**
     * 状态描述
     */
    @ApiModelProperty(value = "状态描述")
    private String statusMsg;

    /**
     * 结算日期：yyyyMMdd
     */
    @ApiModelProperty(value = "结算日期：yyyyMMdd")
    private String settleDate;

    /**
     * 结算时间：HHmmss
     */
    @ApiModelProperty(value = "结算时间：HHmmss")
    private String settleTime;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 最后更新时间
     */
    @ApiModelProperty(value = "最后更新时间")
    private LocalDateTime updatedTime;

    /**
     * 备用字段1
     */
    @ApiModelProperty(value = "备用字段1")
    private String ext1;

    /**
     * 备用字段2
     */
    @ApiModelProperty(value = "备用字段2")
    private String ext2;

    /**
     * 备用字段3
     */
    @ApiModelProperty(value = "备用字段3")
    private String ext3;

}
