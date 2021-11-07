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
import java.util.Date;

/**
 * 商户订单流水表
 *
 * @author pigx code generator
 * @date 2021-03-03 16:39:25
 */
@Data
@TableName("mch_ord_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商户订单流水表")
public class MchOrdLog extends Model<MchOrdLog> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String id;
    /**
     * 商户请求订单号
     */
    @ApiModelProperty(value="商户请求订单号")
    private String mchOrdId;
    /**
     * 业务系统id
     */
    @ApiModelProperty(value="业务系统id")
    private String bizSysId;
    /**
     * 主单支付流水号
     */
    @ApiModelProperty(value="主单支付流水号")
    private String masterOrdId;
    /**
     * 主单请求订单号
     */
    @ApiModelProperty(value="主单请求订单号")
    private String masterReqOrdId;
    /**
     * 商户号
     */
    @ApiModelProperty(value="商户号")
    private String merchantId;
    /**
     * 付款方用户号
     */
    @ApiModelProperty(value="付款方用户号")
    private String bizUsrId;
    /**
     * 订单金额
     */
    @ApiModelProperty(value="订单金额")
    private BigDecimal ordAmt;
	/**
	 * 费项
	 */
	@ApiModelProperty(value="费项")
	private String feeType;
    /**
     * 手续费
     */
    @ApiModelProperty(value="手续费")
    private BigDecimal feeAmt;
	/**
	 * 通道手续费
	 */
	@ApiModelProperty(value="通道手续费")
	private BigDecimal channelFeeAmt;
	/**
	 * 平台手续费
	 */
	@ApiModelProperty(value="平台手续费")
	private BigDecimal platFeeAmt;
	/**
	 * 商户实际到账金额
	 */
	@ApiModelProperty(value="商户实际到账金额")
	private BigDecimal mchActualAmt;
    /**
     * 请求日期
     */
    @ApiModelProperty(value="请求日期")
    private String txnDate;
    /**
     * 请求时间
     */
    @ApiModelProperty(value="请求时间")
    private String txnTime;
    /**
     * 支付截至时间
     */
    @ApiModelProperty(value="支付截至时间")
    private String payEndTime;
    /**
     * 交易状态
     */
    @ApiModelProperty(value="交易状态")
    private String txnStatus;
    /**
     * 对账状态
     */
    @ApiModelProperty(value="对账状态")
    private String chkStatus;
    /**
     * 对账日期
     */
    @ApiModelProperty(value="对账日期")
    private String chkDate;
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
     * 渠道成本
     */
    @ApiModelProperty(value="渠道成本")
    private BigDecimal chnCost;
    /**
     * 已退款次数
     */
    @ApiModelProperty(value="已退款次数")
    private Integer refCnt;
    /**
     * 已退款金额
     */
    @ApiModelProperty(value="已退款金额")
    private BigDecimal refAmt;
    /**
     * 付款账户
     */
    @ApiModelProperty(value="付款账户")
    private String settlePayAcct;
    /**
     * 收款账户
     */
    @ApiModelProperty(value="收款账户")
    private String settleRecvAcct;
    /**
     * 结算状态
     */
    @ApiModelProperty(value="结算状态")
    private String settleStatus;
    /**
     * 记账状态
     */
    @ApiModelProperty(value="记账状态")
    private String acctStatus;
    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;
    /**
     * 返回码
     */
    @ApiModelProperty(value="返回码")
    private String respCode;
    /**
     * 返回描述
     */
    @ApiModelProperty(value="返回描述")
    private String respMsg;
    /**
     * 创建日期
     */
    @ApiModelProperty(value="创建日期")
    private String crtDate;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private Date crtTime;
    /**
     * 修改时间
     */
    @ApiModelProperty(value="修改时间")
    private Date updTime;

	/**
	 * 是否已发送通知
	 */
	@ApiModelProperty(value="是否已发送通知")
	private String isNotify;

	/**
	 * 商品描述
	 */
	@ApiModelProperty(value="商品描述")
	private String description;

    }
