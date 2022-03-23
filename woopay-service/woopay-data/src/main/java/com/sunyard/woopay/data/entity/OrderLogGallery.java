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
 * 订单支付通道流水表
 *
 * @author li.xiang
 * @date 2021-11-30 12:08:21
 */
@Data
@TableName("order_log_gallery")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "订单支付通道流水表")
public class OrderLogGallery extends Model<OrderLogGallery> {

    private static final long serialVersionUID = 1L;

    /**
     * 支付通道流水号
     */
    @TableId
    @ApiModelProperty(value="支付通道流水号")
    private String galleryOrderId;

	/**
	 * 通道编号
	 */
	@ApiModelProperty(value="通道编号")
	private String galleryId;

    /**
     * 所属订单编号
     */
    @ApiModelProperty(value="所属订单编号")
    private String orderId;

    /**
     * 订单类别
     */
    @ApiModelProperty(value="订单类别")
    private String orderType;
	/**
	 * 支付方式
	 */
	@ApiModelProperty(value = "支付方式")
	private String payMethId;
    /**
     * 付款方编号
     */
    @ApiModelProperty(value="付款方编号")
    private String pyerNo;

    /**
     * 付款方账号
     */
    @ApiModelProperty(value="付款方账号")
    private String pyerId;

    /**
     * 付款方名称
     */
    @ApiModelProperty(value="付款方名称")
    private String pyerName;

    /**
     * 收款方编号
     */
    @ApiModelProperty(value="收款方编号")
    private String pyeeNo;

    /**
     * 收款方账号
     */
    @ApiModelProperty(value="收款方账号")
    private String pyeeId;

    /**
     * 收款方名称
     */
    @ApiModelProperty(value="收款方名称")
    private String pyeeName;

    /**
     * 交易金额
     */
    @ApiModelProperty(value="交易金额")
    private BigDecimal amt;

    /**
     * 渠道手续费
     */
    @ApiModelProperty(value="渠道手续费")
    private BigDecimal galleryFeeAmt;

    /**
     * 实际到账金额
     */
    @ApiModelProperty(value="实际到账金额")
    private BigDecimal actualAmt;

    /**
     * 交易状态
     */
    @ApiModelProperty(value="交易状态")
    private String trxStatus;

	/**
	 * 交易完成时间
	 */
	@ApiModelProperty(value="交易完成时间")
	private String trxPayTime;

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
	@TableField(typeHandler = JacksonTypeHandler.class)
    @ApiModelProperty(value="备用4")
    private Object reserve4;

}
