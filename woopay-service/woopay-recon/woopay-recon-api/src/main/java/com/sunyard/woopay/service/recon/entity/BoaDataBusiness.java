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

package com.sunyard.woopay.service.recon.entity;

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
 * 对账业务数据表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Data
@TableName("boa_data_business")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账业务数据表")
public class BoaDataBusiness extends Model<BoaDataBusiness> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String id;
    /**
     * 事件ID
     */
    @ApiModelProperty(value="事件ID")
    private String eventId;
    /**
     * 流程编号
     */
    @ApiModelProperty(value="流程编号")
    private String processId;
    /**
     * 订单编号
     */
    @ApiModelProperty(value="订单编号")
    private String orderId;
	/**
	 * 订单类型：01-支付 02-退款
	 */
	@ApiModelProperty(value="订单类型：01-支付 02-退款")
	private String orderType;
    /**
     * 订单金额
     */
    @ApiModelProperty(value="订单金额")
    private BigDecimal orderAmount;
    /**
     * 订单状态
     */
    @ApiModelProperty(value="订单状态")
    private String orderStatus;
    /**
     * 对账订单数据（JSON）
     */
    @ApiModelProperty(value="对账订单数据（JSON）")
    private Object orderData;
    /**
     * 对账日期（yyyyMMdd）
     */
    @ApiModelProperty(value="对账日期（yyyyMMdd）")
    private String boaDate;
    /**
     * 对账状态（I-未对账 S-已对账）
     */
    @ApiModelProperty(value="对账状态（I-未对账 S-已对账）")
    private String boaStatus;
    /**
     * 自定义参数（JSON）
     */
    @ApiModelProperty(value="自定义参数（JSON）")
    private Object metadata;
    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

	public BoaDataBusiness() {
	}

	public BoaDataBusiness(String eventId, String processId) {
		this.eventId = eventId;
		this.processId = processId;
	}

	public BoaDataBusiness(String id, String eventId, String processId, String orderId, BigDecimal orderAmount, String orderStatus, Object orderData, String boaDate, String boaStatus, Object metadata, LocalDateTime createdTime) {
		this.id = id;
		this.eventId = eventId;
		this.processId = processId;
		this.orderId = orderId;
		this.orderAmount = orderAmount;
		this.orderStatus = orderStatus;
		this.orderData = orderData;
		this.boaDate = boaDate;
		this.boaStatus = boaStatus;
		this.metadata = metadata;
		this.createdTime = createdTime;
	}
}
