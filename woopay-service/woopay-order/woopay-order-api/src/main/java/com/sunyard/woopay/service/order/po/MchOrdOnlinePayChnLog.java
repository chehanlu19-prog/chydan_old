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
 * 商户线上支付通道流水表
 *
 * @author pigx code generator
 * @date 2021-03-03 16:39:26
 */
@Data
@TableName("mch_ord_online_pay_chn_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商户线上支付通道流水表")
public class MchOrdOnlinePayChnLog extends Model<MchOrdOnlinePayChnLog> {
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
     * 商户号
     */
    @ApiModelProperty(value="商户号")
    private String merchantId;
    /**
     * 商户单流水号
     */
    @ApiModelProperty(value="商户单流水号")
    private String mchOrdId;
    /**
     * 商户支付流水号
     */
    @ApiModelProperty(value="商户支付流水号")
    private String mchPayOrdId;
	/**
	 * 渠道请求支付流水号
	 */
	@ApiModelProperty(value="渠道请求支付流水号")
	private String chnReqPayOrdId;
    /**
     * 订单金额
     */
    @ApiModelProperty(value="订单金额")
    private BigDecimal ordAmt;
    /**
     * 商户手续费
     */
    @ApiModelProperty(value="商户手续费")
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
     * 上游返回日期
     */
    @ApiModelProperty(value="上游返回日期")
    private String bankDate;
    /**
     * 上游返回流水
     */
    @ApiModelProperty(value="上游返回流水")
    private String bankSeqId;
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
    }
