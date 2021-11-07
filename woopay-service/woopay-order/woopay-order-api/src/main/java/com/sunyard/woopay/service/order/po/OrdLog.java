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
 * 订单主表流水
 *
 * @author pigx code generator
 * @date 2021-03-03 16:39:26
 */
@Data
@TableName("ord_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "订单主表流水")
public class OrdLog extends Model<OrdLog> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String id;
    /**
     * 业务系统编号
     */
    @ApiModelProperty(value="业务系统编号")
    private String bizSysId;
    /**
     * 付款方用户号
     */
    @ApiModelProperty(value="付款方用户号")
    private String bizUsrId;
    /**
     * 支付订单号
     */
    @ApiModelProperty(value="支付订单号")
    private String payOrdId;
    /**
     * 请求订单号
     */
    @ApiModelProperty(value="请求订单号")
    private String reqOrdId;
	/**
	 * 渠道请求支付流水号
	 */
	@ApiModelProperty(value="渠道请求支付流水号")
	private String chnReqPayOrdId;
    /**
     * 业务类型
     */
    @ApiModelProperty(value="业务类型")
    private String bizType;
    /**
     * 订单类型
     */
    @ApiModelProperty(value="订单类型")
    private String ordType;
	/**
	 * 结算类型
	 */
	@ApiModelProperty(value="结算类型")
	private String settleType;
    /**
     * 终端类型
     */
    @ApiModelProperty(value="终端类型")
    private String terminalType;
    /**
     * 应用类型
     */
    @ApiModelProperty(value="应用类型")
    private String appType;
    /**
     * 终端 IP
     */
    @ApiModelProperty(value="终端 IP")
    private String terminalIp;
    /**
     * 订单来源
     */
    @ApiModelProperty(value="订单来源")
    private String ordSource;
    /**
     * 订单标题
     */
    @ApiModelProperty(value="订单标题")
    private String subject;
    /**
     * 订单总金额
     */
    @ApiModelProperty(value="订单总金额")
    private BigDecimal ordAmt;
    /**
     * 系统支付金额
     */
    @ApiModelProperty(value="系统支付金额")
    private BigDecimal sysPayAmt;
    /**
     * 系统优惠金额
     */
    @ApiModelProperty(value="系统优惠金额")
    private BigDecimal sysDiscountAmt;
    /**
     * 通道支付金额
     */
    @ApiModelProperty(value="通道支付金额")
    private BigDecimal channelPayAmt;
    /**
     * 通道优惠金额
     */
    @ApiModelProperty(value="通道优惠金额")
    private BigDecimal channelDiscountAmt;
	/**
	 * 系统费项
	 */
	@ApiModelProperty(value="系统费项")
	private String feeType;
	/**
     * 订单手续费
     */
    @ApiModelProperty(value="订单手续费")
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
     * 返回地址
     */
    @ApiModelProperty(value="返回地址")
    private String returnUrl;
    /**
     * 通知地址
     */
    @ApiModelProperty(value="通知地址")
    private String notifyUrl;
    /**
     * 中断地址
     */
    @ApiModelProperty(value="中断地址")
    private String quitUrl;
    /**
     * 超时时间 
     */
    @ApiModelProperty(value="超时时间 ")
    private String overTime;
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
     * 虚拟账记账状态
     */
    @ApiModelProperty(value="虚拟账记账状态")
    private String acctStatus;
    /**
     * 记账日期
     */
    @ApiModelProperty(value="记账日期")
    private String acctDate;
	/**
	 * 网关渠道
	 */
	@ApiModelProperty(value="网关渠道")
	private String gateChnId;
    /**
     * 网关银行
     */
    @ApiModelProperty(value="网关银行")
    private String gateBankId;
    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;
    /**
     * 创建日期
     */
    @ApiModelProperty(value="创建日期")
    private String[] crtDate;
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
	 * 平台名称
	 */
	@ApiModelProperty(value="平台名称")
	private String platName;

    }
