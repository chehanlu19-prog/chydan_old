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

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;

/**
 * 对账消息通知dto
 * @author li.xiang
 * @date 2022-03-17 15:04:44
 */
@Data
@ApiModel(value = "订单对账DTO")
public class MessageNotifyDto {

    /**
     * 事件编号
     */
    @ApiModelProperty(value="事件编号")
    private String eventId;

    /**
     * 事件类型
     */
    @ApiModelProperty(value="事件类型")
    private String eventType;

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
     * 对账节点
     */
    @ApiModelProperty(value="对账节点")
    private String reconNode;

	/**
	 * 跳转地址
	 */
	@ApiModelProperty(value="对账节点")
	private String pageUrl;

    /**
     * 订单总笔数
     */
    @ApiModelProperty(value="订单总笔数")
    private String orderNum;

	/**
	 * 还款总笔数
	 */
	@ApiModelProperty(value="还款总笔数")
	private String repaymentNum;

	/**
	 * 退款总笔数
	 */
	@ApiModelProperty(value="退款总笔数")
	private String refundNum;

	/**
	 * 总金额
	 */
	@ApiModelProperty(value="总金额")
	private String totalAmt;

}
