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
public class OrderReconErrDtl {

    /**
     * 通道订单编号
     */
    @ApiModelProperty(value="通道订单编号")
    private String galleryOrderId;

    /**
     * 分账订单编号
     */
    @ApiModelProperty(value="分账订单编号")
    private String splitOrderId;

    /**
     * 交易金额
     */
    @ApiModelProperty(value="交易金额")
    private BigDecimal orderAmt;

    /**
     * 交易状态
     */
    @ApiModelProperty(value="交易状态")
    private String orderStatus;

    /**
     * 交易状态描述
     */
    @ApiModelProperty(value="交易状态描述")
    private String orderStatusDesc;
}
