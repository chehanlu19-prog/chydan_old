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
 * 订单退款主表流水
 *
 * @author pigx code generator
 * @date 2021-03-09 14:32:26
 */
@Data
@TableName("ref_ord_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "订单退款主表流水")
public class RefOrdLog extends Model<RefOrdLog> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String id;
    /**
     * 业务系统id
     */
    @ApiModelProperty(value="业务系统id")
    private String bizSysId;
    /**
     * 收款方用户号
     */
    @ApiModelProperty(value="收款方用户号")
    private String bizUsrId;
    /**
     * 请求退款单号
     */
    @ApiModelProperty(value="请求退款单号")
    private String reqRefOrdId;
	/**
	 * 退款业务流水号
	 */
	@ApiModelProperty(value="退款业务流水号")
	private String refOrdId;
    /**
     * 交易类型
     */
    @ApiModelProperty(value="交易类型")
    private String txnType;
    /**
     * 请求退款日期
     */
    @ApiModelProperty(value="请求退款日期")
    private String reqRefDate;
    /**
     * 请求退款时间
     */
    @ApiModelProperty(value="请求退款时间")
    private String reqRefTime;
    /**
     * 退款金额
     */
    @ApiModelProperty(value="退款金额")
    private BigDecimal refAmt;
    /**
     * 交易状态
     */
    @ApiModelProperty(value="交易状态")
    private String txnStatus;
    /**
     * 原支付订单号
     */
    @ApiModelProperty(value="原支付订单号")
    private String orgPayOrdId;
    /**
     * 原请求订单号
     */
    @ApiModelProperty(value="原请求订单号")
    private String orgReqOrdId;
    /**
     * 退款来源
     */
    @ApiModelProperty(value="退款来源")
    private String refundSource;
    /**
     * 操作员
     */
    @ApiModelProperty(value="操作员")
    private String operator;
    /**
     * 返回码
     */
    @ApiModelProperty(value="返回码")
    private String respCode;
    /**
     * 返回信息
     */
    @ApiModelProperty(value="返回信息")
    private String respMsg;
    /**
     * 对账状态
     */
    @ApiModelProperty(value="对账状态")
    private String chkStatus;
    /**
     * 记账状态
     */
    @ApiModelProperty(value="记账状态")
    private String acctStatus;
    /**
     * 记账日期
     */
    @ApiModelProperty(value="记账日期")
    private String acctDate;
    /**
     * 记账流水
     */
    @ApiModelProperty(value="记账流水")
    private String acctSeqId;
    /**
     * 网关银行
     */
    @ApiModelProperty(value="网关银行")
    private String gateBankId;
    /**
     * 网关渠道
     */
    @ApiModelProperty(value="网关渠道")
    private String gateChnId;
	/**
	 * 退款原因
	 */
	@ApiModelProperty(value="网关渠道")
	private String refReason;
    /**
     * 创建日期
     */
    @ApiModelProperty(value="创建日期")
    private String crtDate;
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
