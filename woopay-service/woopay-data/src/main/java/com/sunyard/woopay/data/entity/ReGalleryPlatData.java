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
 * 平台通道数据表
 *
 * @author li.xiang
 * @date 2022-03-04 10:48:27
 */
@Data
@TableName("re_gallery_plat_data")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "平台通道数据表")
public class ReGalleryPlatData extends Model<ReGalleryPlatData> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
//    @TableId
//    @ApiModelProperty(value="主键")
//    private Long id;

    /**
     * 平台通道数据编号
     */
    @TableId
    @ApiModelProperty(value="平台通道数据编号")
    private String platGalleryDataId;

    /**
     * 通道编号
     */
    @ApiModelProperty(value="通道编号")
    private String galleryId;

    /**
     * 所属源类型-M 商户/ P 平台/ F 资金方
     */
    @ApiModelProperty(value="所属源类型")
    private String pyerSrcTp;

    /**
     * 对账进度编号
     */
    @ApiModelProperty(value="对账进度编号")
    private String processId;

    /**
     * 对账日期
     */
    @ApiModelProperty(value="对账日期")
    private String billDate;

	/**
	 * 对账状态
	 */
	@ApiModelProperty(value="对账状态")
	private String reconStatus;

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
     * 分账类型：订单类别为分账类型时必填，00 平台服务费 01 商户退款备付金 02 资方放款03 营销放款 04 退商户 05 退资方 06 退营销
     */
    @ApiModelProperty(value="分账类型：订单类别为分账类型时必填，00 平台服务费 01 商户退款备付金 02 资方放款03 营销放款 04 退商户 05 退资方 06 退营销")
    private String splitType;

	/**
	 * 是否通道对账：Y 是 N 否（Y 是：原分账流水表的所属源类型不一致，通道流水表所有交易成功的）
	 */
	@ApiModelProperty(value="Y 是 N 否（Y 是：原分账流水表的所属源类型不一致，通道流水表所有交易成功的）")
	private String isGalleryRe;

    /**
     * 分账流水编号
     */
    @ApiModelProperty(value="分账流水编号")
    private String splitId;

    /**
     * 调整订单编号
     */
    @ApiModelProperty(value="调整订单编号")
    private String adjustId;

    /**
     * 通道交易流水号
     */
    @ApiModelProperty(value="通道交易流水号")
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
	 * 交易完成时间
	 */
	@ApiModelProperty(value="交易完成时间")
	private String trxPayTime;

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
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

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
     * 中金通道实收手续费
     */
    @ApiModelProperty(value="中金通道实收手续费")
    private BigDecimal galleryActualFeeAmt;

}
