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
 * 退款订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:53
 */
@Data
@TableName("order_log_refund")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "退款订单流水表")
public class OrderLogRefund extends Model<OrderLogRefund> {
private static final long serialVersionUID = 1L;

    /**
     * 订单编号
     */
    @TableId
    @ApiModelProperty(value="订单编号")
    private String refundId;
    /**
     * 父订单编号
     */
    @ApiModelProperty(value="父订单编号")
    private String prntRefundId;
    /**
     * 外部订单编号
     */
    @ApiModelProperty(value="外部订单编号")
    private String outRefundId;
	/**
	 * 退款类型
	 */
	@ApiModelProperty(value="退款类型")
	private String refundType;
    /**
     * 请求时间
     */
    @ApiModelProperty(value="请求时间")
    private LocalDateTime reqTime;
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

	/**
	 * 通知地址
	 */
	@ApiModelProperty(value="通知地址")
	private String notifyUrl;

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
     * 支付通道编号
     */
    @ApiModelProperty(value="支付通道编号")
    private String galleryId;
    /**
     * 币种
     */
    @ApiModelProperty(value="币种")
    private String currency;
    /**
     * 订单总金额
     */
    @ApiModelProperty(value="订单总金额")
    private BigDecimal orderSumAmt;
    /**
     * 订单应退金额
     */
    @ApiModelProperty(value="订单应退金额")
    private BigDecimal orderShRefundAmt;
    /**
     * 通道手续费
     */
    @ApiModelProperty(value="通道手续费")
    private BigDecimal galleryFeeAmt;
    /**
     * 退款原因
     */
    @ApiModelProperty(value="退款原因")
    private String reason;
	/**
	 * 通道退款时间
	 */
	@ApiModelProperty(value="通道退款时间")
	private String refundTime;
	/**
	 * 分账状态
	 */
	@ApiModelProperty(value="分账状态")
	private String splitStatus;
	/**
	 * 通知信贷状态
	 */
	@ApiModelProperty(value="通知信贷状态")
	private String notifyCreditStatus;
    /**
     * 订单状态
     */
    @ApiModelProperty(value="订单状态")
    private String refundStatus;
    /**
     * 订单状态备注
     */
    @ApiModelProperty(value="订单状态备注")
    private String refundStatusDesc;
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
     * 对账状态
     */
    @ApiModelProperty(value="对账状态")
    private String reconStatus;
    /**
     * 对账日期
     */
    @ApiModelProperty(value="对账日期")
    private String reconDate;
    /**
     * 退款源订单号
     */
    @ApiModelProperty(value="退款源订单号")
    private String refundOriOrderId;
    /**
     * 落账处理状态
     */
    @ApiModelProperty(value="落账处理状态")
    private String chargeOffStatus;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;
    /**
     * 最后更新时间
     */
    @ApiModelProperty(value="最后更新时间")
    private LocalDateTime updatedTime;
    /**
     * 删除标记
     */
    @ApiModelProperty(value="删除标记")
    private String deletedFlag;
    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private Object remark;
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
	 * 客户向资方申请退款状态
	 */
	@ApiModelProperty(value = "退款申请状态")
	private String refundApplyStatus;
}
