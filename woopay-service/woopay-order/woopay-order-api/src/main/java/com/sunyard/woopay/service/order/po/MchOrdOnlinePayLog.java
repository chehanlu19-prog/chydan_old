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
 * 商户线上支付流水表
 *
 * @author pigx code generator
 * @date 2021-03-03 16:39:26
 */
@Data
@TableName("mch_ord_online_pay_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商户线上支付流水表")
public class MchOrdOnlinePayLog extends Model<MchOrdOnlinePayLog> {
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
     * 商户号（收款人）
     */
    @ApiModelProperty(value="商户号（收款人）")
    private String merchantId;
    /**
     * 用户号
     */
    @ApiModelProperty(value="用户号")
    private String bizUsrId;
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
	 * 记账流水号
	 */
	@ApiModelProperty(value="记账流水号")
	private String acctSeqId;
	/**
	 * 记账日期
	 */
	@ApiModelProperty(value="记账日期")
	private String acctDate;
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
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;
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


