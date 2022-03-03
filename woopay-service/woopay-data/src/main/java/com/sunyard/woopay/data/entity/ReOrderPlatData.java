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
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 平台订单数据表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@Data
@TableName("re_order_plat_data")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "平台订单数据表")
public class ReOrderPlatData extends Model<ReOrderPlatData> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private Long id;

    /**
     * 平台订单数据编号
     */
    @ApiModelProperty(value="平台订单数据编号")
    private String platOrderDataId;

    /**
     * 流程编号
     */
    @ApiModelProperty(value="流程编号")
    private Integer processId;

    /**
     * 对账日期
     */
    @ApiModelProperty(value="对账日期")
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
     * 订单类别：00-支付、01-退款、06 还款
     */
    @ApiModelProperty(value="订单类别：00-支付、01-退款、06 还款")
    private String orderType;

    /**
     * 订单标题
     */
    @ApiModelProperty(value="订单标题")
    private String subject;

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
     * 订单总金额
     */
    @ApiModelProperty(value="订单总金额")
    private BigDecimal orderSumAmt;

    /**
     * 订单应付金额
     */
    @ApiModelProperty(value="订单应付金额")
    private BigDecimal orderPayAmt;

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
     * 资方垫支金额
     */
    @ApiModelProperty(value="资方垫支金额")
    private BigDecimal funderPayAmt;

    /**
     * 资金方垫资状态：1 待垫资、2 垫资中  3 已垫资 4 垫资失败 5 已记账 6 已通知
     */
    @ApiModelProperty(value="资金方垫资状态：1 待垫资、2 垫资中  3 已垫资 4 垫资失败 5 已记账 6 已通知")
    private String funderPayStatus;

    /**
     * 资方编号
     */
    @ApiModelProperty(value="资方编号")
    private String funderId;

    /**
     * 通道交易流水号
     */
    @ApiModelProperty(value="通道交易流水号")
    private String galleryOrderId;

    /**
     * 交易状态
     */
    @ApiModelProperty(value="交易状态")
    private String txnStatus;

    /**
     * 交易金额
     */
    @ApiModelProperty(value="交易金额")
    private BigDecimal payAmt;

    /**
     * 通道手续费
     */
    @ApiModelProperty(value="通道手续费")
    private BigDecimal galleryFeeAmt;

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

}
