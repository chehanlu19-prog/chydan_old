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
 * 账户流水表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@Data
@TableName("acct_log_trade")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "账户流水表")
public class AcctLogTrade extends Model<AcctLogTrade> {
private static final long serialVersionUID = 1L;

    /**
     * 流水编号
     */
    @TableId
    @ApiModelProperty(value="流水编号")
    private String acctId;
    /**
     * 账户号
     */
    @ApiModelProperty(value="账户号")
    private String acctNo;
    /**
     * 电子账簿号
     */
    @ApiModelProperty(value="电子账簿号")
    private String bookNo;
    /**
     * 交易场景
     */
    @ApiModelProperty(value="交易场景")
    private String trxScenes;
    /**
     * 订单编号
     */
    @ApiModelProperty(value="订单编号")
    private String orderId;
    /**
     * 源流水编号
     */
    @ApiModelProperty(value="源流水编号")
    private String srcAcctId;
    /**
     * 账务类型
     */
    @ApiModelProperty(value="账务类型")
    private String type;
    /**
     * 动账方向
     */
    @ApiModelProperty(value="动账方向")
    private String acctDrctn;
    /**
     * 记账金额
     */
    @ApiModelProperty(value="记账金额")
    private BigDecimal acctAmt;
    /**
     * 记入余额类型
     */
    @ApiModelProperty(value="记入余额类型：01-可用余额 02-在途余额 03-冻结余额")
    private String acctAmtType;
    /**
     * 记账日期
     */
    @ApiModelProperty(value="记账日期")
    private String acctDate;
    /**
     * 币种
     */
    @ApiModelProperty(value="币种")
    private String currency;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;
    /**
     * 修改时间
     */
    @ApiModelProperty(value="修改时间")
    private LocalDateTime updatedTime;
    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;
    /**
     * 备用1
     */
    @ApiModelProperty(value="备用1")
    private String reserve1;
    /**
     * 备用2
     */
    @ApiModelProperty(value="备用2")
    private String reserve2;
    /**
     * 备用3
     */
    @ApiModelProperty(value="备用3")
    private String reserve3;
    /**
     * 备用4
     */
    @ApiModelProperty(value="备用4")
    private Object reserve4;
    }
