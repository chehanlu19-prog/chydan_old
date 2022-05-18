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
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 通道账单数据表
 *
 * @author li.xiang
 * @date 2022-03-04 10:48:27
 */
@Data
@TableName("re_gallery_bill_data")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "通道账单数据表")
public class ReGalleryBillData extends Model<ReGalleryBillData> {

    private static final long serialVersionUID = 1L;

    /**
     * 通道数据编号
     */
    @TableId
    @ApiModelProperty(value="通道数据编号")
    private String galleryDataId;

	/**
	 * 通道编号
	 */
	@ApiModelProperty(value="通道编号")
	private String galleryId;

    /**
     * 对账进度编号
     */
    @ApiModelProperty(value="对账进度编号")
    private String processId;

    /**
     * 节点编号
     */
    @ApiModelProperty(value="节点编号")
    private String nodeId;

    /**
     * 订单编号
     */
    @ApiModelProperty(value="订单编号")
    private String orderId;

	/**
	 * 账单日期
	 */
	@ApiModelProperty(value="账单日期")
	private LocalDate billDate;

    /**
     * 交易日期
     */
    @ApiModelProperty(value="交易日期")
    private String txnDate;

    /**
     * 交易类型,请求支付平台的交易类型5011、5012
     */
    @ApiModelProperty(value="交易类型,请求支付平台的交易类型5011、5012")
    private String txnType;

    /**
     * 产品类型：（仅交易类型为 5011、5012 时，此字段有值，枚举如下）00-余额支付10-快捷支付11-信用卡分期20-网银支付30-代收支付40-聚合支付42=条码支付50-O2O 支付60-POS 支付70-分账80-跳转支付
     */
    @ApiModelProperty(value="产品类型：（仅交易类型为 5011、5012 时，此字段有值，枚举如下）00-余额支付10-快捷支付11-信用卡分期20-网银支付30-代收支付40-聚合支付42=条码支付50-O2O 支付60-POS 支付70-分账80-跳转支付")
    private String productType;

    /**
     * 交易金额
     */
    @ApiModelProperty(value="交易金额")
    private BigDecimal txnAmt;

    /**
     * 交易状态：20-处理中30-成功40-失败
     */
    @ApiModelProperty(value="交易状态：20-处理中30-成功40-失败")
    private String txnStatus;

    /**
     * 通道交易流水号
     */
    @ApiModelProperty(value="通道交易流水号")
    private String galleryOrderId;
	/**
	 * 原交易流水号
	 */
	@ApiModelProperty(value="原交易流水号")
	private String oriGalleryOrderId;

    /**
     * 结算标识
     */
    @ApiModelProperty(value="结算标识")
    private String settleFlag;

    /**
     * 结算金额
     */
    @ApiModelProperty(value="结算金额")
    private BigDecimal settleAmt;

    /**
     * 通道应收服务费
     */
    @ApiModelProperty(value="通道应收服务费")
    private BigDecimal recvFeeAmt;

    /**
     * 支付平台应退服务费
     */
    @ApiModelProperty(value="支付平台应退服务费")
    private BigDecimal refundFeeAmt;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String subject;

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
