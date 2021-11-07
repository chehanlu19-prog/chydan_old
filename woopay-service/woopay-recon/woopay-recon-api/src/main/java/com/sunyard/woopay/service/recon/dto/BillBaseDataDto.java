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

package com.sunyard.woopay.service.recon.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 对账单数据表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Data
public class BillBaseDataDto {

	/**
	 * 订单编号
	 */
	@ApiModelProperty(value="平台订单编号")
	private String eventId;
	/**
	 * 订单编号
	 */
	@ApiModelProperty(value="平台订单编号")
	private String processId;

    /**
     * 订单编号
     */
    @ApiModelProperty(value="平台订单编号")
    private String orderId;

    /**
     * 订单金额
     */
    @ApiModelProperty(value="订单金额")
    private String orderAmount;

	/**
	 * 订单类型
	 */
	@ApiModelProperty(value="订单类型")
	private String orderType;

    /**
     * 订单状态
     */
    @ApiModelProperty(value="订单状态")
    private String orderStatus;

	/**
	 * 删除标记
	 */
	@ApiModelProperty(value="删除标记")
    private String delFlag;
}
