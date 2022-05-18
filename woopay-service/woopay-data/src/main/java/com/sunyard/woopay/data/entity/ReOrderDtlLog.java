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
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 订单对账结果明细表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@Data
@TableName("re_order_dtl_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "订单对账结果明细表")
public class ReOrderDtlLog extends Model<ReOrderDtlLog> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String orderDtlId;

    /**
     * 流程编号
     */
    @ApiModelProperty(value="流程编号")
    private String processId;

    /**
     * 对账日期
     */
    @ApiModelProperty(value="对账日期")
    private LocalDate reconDate;

	/**
	 * 账单日期
	 */
	@ApiModelProperty(value="账单日期")
	private String billDate;

    /**
     * 订单号
     */
    @ApiModelProperty(value="订单号")
    private String orderId;

    /**
     * 外部订单编号
     */
    @ApiModelProperty(value="外部订单编号")
    private String outOrderId;

    /**
     * 订单类别
     */
    @ApiModelProperty(value="订单类别")
    private String orderType;

    /**
     * 订单标题
     */
    @ApiModelProperty(value="订单标题")
    private String subject;

    /**
     * 支付通道编号
     */
    @ApiModelProperty(value="支付通道编号")
    private String galleryId;

    /**
     * 商户编号
     */
    @ApiModelProperty(value="商户编号")
    private String merchantId;

    /**
     * 商户名称
     */
    @ApiModelProperty(value="商户名称")
    private String merchantName;

    /**
     * 门店编号
     */
    @ApiModelProperty(value="门店编号")
    private String storeId;

    /**
     * 门店名称
     */
    @ApiModelProperty(value="门店名称")
    private String storeName;

    /**
     * 客户编号
     */
    @ApiModelProperty(value="客户编号")
    private String customerId;

    /**
     * 客户名称
     */
    @ApiModelProperty(value="客户名称")
    private String customerName;

    /**
     * 资金方编号
     */
    @ApiModelProperty(value="资金方编号")
    private String funderId;

    /**
     * 资金方名称
     */
    @ApiModelProperty(value="资金方名称")
    private String funderName;

	/**
	 * 交易完成时间
	 */
	@ApiModelProperty(value="交易完成时间")
	private String trxPayTime;

	/**
	 * 交易生成时间
	 */
	@ApiModelProperty(value="交易生成时间")
	private LocalDateTime trxPayCreateTime;

    /**
     * 订单总金额
     */
    @ApiModelProperty(value="订单总金额")
    private BigDecimal orderSumAmt;

    /**
     * 订单实付金额(应付金额-当前订单的营销金额)
     */
    @ApiModelProperty(value="订单实付金额(应付金额-当前订单的营销金额)")
    private BigDecimal orderPayAmt;

    /**
     * 退款源订单号
     */
    @ApiModelProperty(value="退款源订单号")
    private String refundOriOrderId;

    /**
     * 订单总调整金额
     */
    @ApiModelProperty(value="订单总调整金额")
    private BigDecimal orderSumAjustAmt;

    /**
     * 当前订单调整金额
     */
    @ApiModelProperty(value="当前订单调整金额")
    private BigDecimal orderPayAjustAmt;

    /**
     * 平台手续费
     */
    @ApiModelProperty(value="平台手续费")
    private BigDecimal platFeeAmt;

    /**
     * 通道手续费
     */
    @ApiModelProperty(value="通道手续费")
    private BigDecimal galleryFeeAmt;

	/**
	 * 中金通道实收手续费
	 */
	@ApiModelProperty(value="中金通道实收手续费")
	private BigDecimal galleryActualFeeAmt;

    /**
     * 退款备付金
     */
    @ApiModelProperty(value="退款备付金")
    private BigDecimal refundPreAmt;

    /**
     * 商家到账金额
     */
    @ApiModelProperty(value="商家到账金额")
    private BigDecimal merchantActualAmt;

    /**
     * 资方垫资金额
     */
    @ApiModelProperty(value="资方垫资金额")
    private BigDecimal funderPayAmt;

    /**
     * 资金方垫资状态
     */
    @ApiModelProperty(value="资金方垫资状态")
    private String funderPayStatus;

    /**
     * 还款源订单号
     */
    @ApiModelProperty(value="还款源订单号")
    private String repayOriOrderId;

    /**
     * 还款计划编号
     */
    @ApiModelProperty(value="还款计划编号")
    private String repayPlanId;

    /**
     * 订单状态
     */
    @ApiModelProperty(value="订单状态")
    private String txnStatus;

    /**
     * 分账状态
     */
    @ApiModelProperty(value="分账状态")
    private String splitStatus;

    /**
     * 还款状态
     */
    @ApiModelProperty(value="还款状态")
    private String repayStatus;

    /**
     * 落账处理状态
     */
    @ApiModelProperty(value="落账处理状态")
    private String chargeOffStatus;

    /**
     * 对账状态：00 待对账 01 对账中 02 对账成功 03 对账失败
     */
    @ApiModelProperty(value="对账状态：00 待对账 01 对账中 02 对账成功 03 对账失败")
    private String reconStatus;

    /**
     * 异常明细
     */
    @ApiModelProperty(value="异常明细")
    private Object errDetails;

    /**
     * 处理状态
     */
    @ApiModelProperty(value="处理状态")
    private String handlerStatus;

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
     * 父订单编号
     */
    @ApiModelProperty(value="父订单编号")
    private String prntOrderId;

    /**
     * 支付方式：00-全额 01-分期
     */
    @ApiModelProperty(value="支付方式：00-全额 01-分期")
    private String payType;

    /**
     * 退款方式：00-退支付 01-退还款
     */
    @ApiModelProperty(value="退款方式：00-退支付 01-退还款")
    private String refundType;

    /**
     * 平台营销金额
     */
    @ApiModelProperty(value="平台营销金额")
    private String platMktAmt;

    /**
     * 平台营销状态
     */
    @ApiModelProperty(value="平台营销状态")
    private String platMktStatus;

    /**
     * 商户营销金额
     */
    @ApiModelProperty(value="商户营销金额")
    private String merchantMktAmt;

    /**
     * 商户营销状态
     */
    @ApiModelProperty(value="商户营销状态")
    private String merchantMktStatus;

    /**
     * 月度账单标识
     */
    @ApiModelProperty(value="月度账单标识：0-默认 1-不含 2-对平")
    private String isMonthFlag;

    /**
     * 操作者编号
     */
    @ApiModelProperty(value="操作者编号")
    private String operatorId;
    /**
     * 操作者名称
     */
    @ApiModelProperty(value="操作者名称")
    private String operatorName;
    /**
     * 来源
     */
    @ApiModelProperty(value="来源")
    private String source;

}
