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
 * 通道对账结果明细表
 *
 * @author li.xiang
 * @date 2022-03-04 10:48:27
 */
@Data
@TableName("re_gallery_rslt_dtl")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "通道对账结果明细表")
public class ReGalleryRsltDtl extends Model<ReGalleryRsltDtl> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
//    @TableId
//    @ApiModelProperty(value="主键")
//    private Long id;

    /**
     * 通道对账明细编号
     */
    @TableId
    @ApiModelProperty(value="通道对账明细编号")
    private String galleryDtlId;

    /**
     * 节点编号
     */
    @ApiModelProperty(value="节点编号")
    private String nodeId;

    /**
     * 对账进度编号
     */
    @ApiModelProperty(value="对账进度编号")
    private String processId;

	/**
	 * 对账日期
	 */
	@ApiModelProperty(value="对账日期")
	private String reconDate;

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
     * 订单类别：00-支付、01-退款、02-充值、03-提现、04分账、05放款06 还款
     */
    @ApiModelProperty(value="订单类别：00-支付、01-退款、02-充值、03-提现、04分账、05放款06 还款")
    private String orderType;

    /**
     * 分账类型：订单类别为分账类型时必填，00 平台服务费 01 商户退款备付金 02 资方放款03 营销放款04 退商户 05 退资方 06 退营销
     */
    @ApiModelProperty(value="分账类型：订单类别为分账类型时必填，00 平台服务费 01 商户退款备付金 02 资方放款03 营销放款04 退商户 05 退资方 06 退营销")
    private String splitType;

    /**
     * 机构数据编号
     */
    @ApiModelProperty(value="机构数据编号")
    private String platLogId;

    /**
     * 通道流水号
     */
    @ApiModelProperty(value="通道流水号")
    private String galleryOrderId;

	/**
	 * 通道产品类型
	 */
	@ApiModelProperty(value="通道产品类型")
	private String productType;

	/**
	 * 原交易流水号
	 */
	@ApiModelProperty(value="原交易流水号")
	private String oriGalleryOrderId;

    /**
     * 通道手续费
     */
    @ApiModelProperty(value="通道手续费")
    private BigDecimal galleryFeeAmt;

    /**
     * 交易金额
     */
    @ApiModelProperty(value="交易金额")
    private BigDecimal trxAmt;

    /**
     * 实际到账金额
     */
    @ApiModelProperty(value="实际到账金额")
    private BigDecimal actualAmt;

    /**
     * 交易状态：1 待支付、2 支付中、3 已支付、4支付失败
     */
    @ApiModelProperty(value="交易状态：1 待支付、2 支付中、3 已支付、4支付失败")
    private String trxStatus;

    /**
     * 对账状态：02 对账成功
     */
    @ApiModelProperty(value="对账状态：02 对账成功")
    private String reconStatus;

    /**
     * 对账描述
     */
    @ApiModelProperty(value="对账描述")
    private String reconMsg;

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
