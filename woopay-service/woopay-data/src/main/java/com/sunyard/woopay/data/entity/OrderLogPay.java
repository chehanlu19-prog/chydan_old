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

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:56
 */
@Data
@TableName("order_log_pay")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "支付订单流水表")
public class OrderLogPay extends Model<OrderLogPay> {
    private static final long serialVersionUID = 1L;

    /**
     * 订单编号
     */
    @TableId
    @ApiModelProperty(value = "订单编号")
    private String orderId;
    /**
     * 父订单编号
     */
    @ApiModelProperty(value = "父订单编号")
    private String prntOrderId;
    /**
     * 外部订单编号
     */
    @ApiModelProperty(value = "外部订单编号")
    private String outOrderId;
    /**
     * 业务渠道
     */
    @ApiModelProperty(value = "业务渠道")
    private String bizChannel;
    /**
     * 请求时间
     */
    @ApiModelProperty(value = "请求时间")
    private LocalDateTime requestTime;
    /**
     * 支付场景
     */
    @ApiModelProperty(value = "支付场景")
    private String bizScenes;
    /**
     * 支付类型
     */
    @ApiModelProperty(value = "支付类型")
    private String bizType;
    /**
     * 商户编号
     */
    @ApiModelProperty(value = "商户编号")
    private String merchantId;
    /**
     * 商户名称
     */
    @ApiModelProperty(value = "商户名称")
    private String merchantName;
    /**
     * 商户收款账簿号
     */
    @ApiModelProperty(value = "商户收款账簿号")
    private String inAcctNo;
    /**
     * 门店编号
     */
    @ApiModelProperty(value = "门店编号")
    private String storeId;
    /**
     * 门店名称
     */
    @ApiModelProperty(value = "门店名称")
    private String storeName;
    /**
     * 客户编号
     */
    @ApiModelProperty(value = "客户编号")
    private String customerId;
    /**
     * 客户名称
     */
    @ApiModelProperty(value = "客户名称")
    private String customerName;
    /**
     * 资金方编号
     */
    @ApiModelProperty(value = "资金方编号")
    private String funderId;
    /**
     * 资金方名称
     */
    @ApiModelProperty(value = "资金方名称")
    private String funderName;
	/**
	 * 支付方式
	 */
	@ApiModelProperty(value = "支付方式")
	private String payMethId;
    /**
     * 支付通道编号
     */
    @ApiModelProperty(value = "支付通道编号")
    private String galleryId;
    /**
     * 订单标题
     */
    @ApiModelProperty(value = "订单标题")
    private String subject;
    /**
     * 币种
     */
    @ApiModelProperty(value = "币种")
    private String currency;
    /**
     * 订单总金额
     */
    @ApiModelProperty(value = "订单总金额")
    private BigDecimal orderSumAmt;
    /**
     * 订单应付金额
     */
    @ApiModelProperty(value = "订单应付金额")
    private BigDecimal orderPayAmt;
    /**
     * 订单实付金额
     */
    @ApiModelProperty(value = "订单实付金额")
    private BigDecimal payAmt;
    /**
     * 分期规则编号
     */
    @ApiModelProperty(value = "分期规则编号")
    private String ruleId;
    /**
     * 平台手续费
     */
    @ApiModelProperty(value = "平台手续费")
    private BigDecimal platFeeAmt;
    /**
     * 渠道手续费
     */
    @ApiModelProperty(value = "渠道手续费")
    private BigDecimal galleryFeeAmt;
	/**
	 * 退款备付金
	 */
	@ApiModelProperty(value = "退款备付金")
	private BigDecimal refundPreAmt;
    /**
     * 商家到账金额
     */
    @ApiModelProperty(value = "商家到账金额")
    private BigDecimal merchantActualAmt;
    /**
     * 资金方垫资金额
     */
    @ApiModelProperty(value = "资金方垫资金额")
    private BigDecimal funderPayAmt;
    /**
     * 资金方垫资状态
     */
    @ApiModelProperty(value = "资金方垫资状态")
    private String funderPayStatus;
    /**
     * 订单状态
     */
    @ApiModelProperty(value = "订单状态")
    private String orderStatus;
    /**
     * 分账状态
     */
    @ApiModelProperty(value = "分账状态")
    private String splitStatus;
    /**
     * 还款状态
     */
    @ApiModelProperty(value = "还款状态")
    private String repayStatus;
    /**
     * 订单状态备注
     */
    @ApiModelProperty(value = "订单状态备注")
    private String orderStatusDesc;
    /**
     * 返回码
     */
    @ApiModelProperty(value = "返回码")
    private String respCode;
    /**
     * 返回描述
     */
    @ApiModelProperty(value = "返回描述")
    private String respMsg;
    /**
     * 对账状态
     */
    @ApiModelProperty(value = "对账状态")
    private String reconStatus;
    /**
     * 对账日期
     */
    @ApiModelProperty(value = "对账日期")
    private String reconDate;
    /**
     * 订单超时时间
     */
    @ApiModelProperty(value = "订单超时时间")
    private String payOrderOvertime;
	/**
	 * 订单支付时间
	 */
	@ApiModelProperty(value = "订单支付时间")
	private String orderPayTime;
    /**
     * 还款源订单号
     */
    @ApiModelProperty(value = "还款源订单号")
    private String repayOriOrderId;
    /**
     * 借据号
     */
    @ApiModelProperty(value = "借据号")
    private String iouId;
    /**
     * 借款总金额
     */
    @ApiModelProperty(value = "借款总金额")
    private BigDecimal iouSumAmt;
    /**
     * 还款计划编号
     */
    @ApiModelProperty(value = "还款计划编号")
    private String repayPlanId;
    /**
     * 借据生成处理状态
     */
    @ApiModelProperty(value = "借据生成处理状态")
    private String iouCreateStatus;
    /**
     * 落款处理状态
     */
    @ApiModelProperty(value = "落款处理状态")
    private String chargeOffStatus;
    /**
     * 商户备用字段
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    @ApiModelProperty(value = "商户备用字段")
    private Object merchantRemark;
    /**
     * ip及其他设备信息
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    @ApiModelProperty(value = "ip及其他设备信息")
    private Object devcInfo;
    /**
     * 返回地址
     */
    @ApiModelProperty(value = "返回地址")
    private String returnUrl;
    /**
     * 中断地址
     */
    @ApiModelProperty(value = "中断地址")
    private String quitUrl;
    /**
     * 通知地址
     */
    @ApiModelProperty(value = "通知地址")
    private String notifyUrl;
    /**
     * 额度更新状态
     */
    @ApiModelProperty(value = "额度更新状态")
    private String quotaUpdateStatus;
	/**
	 * 支用状态
	 */
	@ApiModelProperty(value = "支用状态")
	private String riskSpendStatus;

	/**
	 * 还款通知状态
	 */
	@ApiModelProperty(value = "还款通知状态")
	private String repayNotifyStatus;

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
     * 删除标记
     */
    @ApiModelProperty(value = "删除标记")
    private String deletedFlag;
    /**
     * 备注
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    @ApiModelProperty(value = "备注")
    private Object remark;
    /**
     * 调信贷中心更新借据及还款计划结果标志 I-初始状态  S-更新成功  F-更新失败  见：RepaymentPlanUpdateFlagEnum枚举
     */
    @ApiModelProperty(value = "调信贷中心更新借据及还款计划结果标志：I-初始状态 S-更新成功  F-更新失败")
    private String reserve1;
    /**
     * 通道支付流水号
     */
    @ApiModelProperty(value = "通道支付流水号")
    private String reserve2;
    /**
     * 订单超时时间
     */
    @ApiModelProperty(value = "订单超时时间")
    private String reserve3;
    /**
     * 备用4
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    @ApiModelProperty(value = "备用4")
    private Object reserve4;

    /**
     * 商品信息
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    @ApiModelProperty(value = "商品信息")
    private Object goodInfoList;
    /**
     * 禁用分期标识
     */
    @ApiModelProperty(value = "禁用分期标识")
    private String disableStg;

    /**
     * 总订单调整金额
     */
	@ApiModelProperty(value = "总订单调整金额")
    private BigDecimal orderSumAjustAmt;

    /**
     * 当前订单调整金额
     */
	@ApiModelProperty(value = "当前订单调整金额")
    private BigDecimal orderPayAjustAmt;

    /**
     * 分期信息
     */
	@ApiModelProperty(value = "分期信息")
    private String stageInfo;

	/**
	 * 交易日期
	 */
	@ApiModelProperty(value = "交易日期")
	private String tradingDate;

	/**
	 * 交易时间
	 */
	@ApiModelProperty(value = "交易时间")
	private String tradingTime;

	/**
	 * 发起方源类型
	 */
	@ApiModelProperty(value = "发起方源类型")
	private String sourceType;


	/**
	 * 发起方源编号
	 */
	@ApiModelProperty(value = "发起方源编号")
	private String sourceId;


	/**
	 * 店员编号
	 */
	@ApiModelProperty(value = "店员编号")
	private String staffId;

	@ApiModelProperty("商品数量")
	private String quantity;

	/**
	 * 撤销放款(收买撤销)  00:放款成功 01:撤销放款
	 */
	@ApiModelProperty(value="撤销放款(收买撤销)  00:放款成功 01:撤销放款")
	private String depositLoanStatus;
}
