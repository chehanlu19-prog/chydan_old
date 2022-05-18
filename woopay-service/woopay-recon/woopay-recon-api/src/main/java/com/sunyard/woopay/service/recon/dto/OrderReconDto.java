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

import java.math.BigDecimal;

/**
 * 订单对账DTO
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@Data
@ApiModel(value = "订单对账DTO")
public class OrderReconDto {

    /**
     * 订单号
     */
    @ApiModelProperty(value="订单号")
    private String orderId;

    /**
     * 交易类型
     * 00-支付、01-退款、02-充值、03-提现、04-分账、06-还款
     */
    @ApiModelProperty(value="交易类型")
    private String txnType;

    /**
     * 费项类型
     * 99-交易金额、00-平台服务费、01-商户退款备付金、02-资方放款、03-营销放款、04-退商户、05-退资方、06-退营销、07-通道手续费
     */
    @ApiModelProperty(value="费项类型")
    private String feeType;

    /**
     * 交易金额
     */
    @ApiModelProperty(value="交易金额")
    private BigDecimal txnAmt;

    /**
     * 交易状态
     */
    @ApiModelProperty(value="交易状态")
    private String txnStatus;
}
