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

import java.util.List;

/**
 * 订单对账异常DTO
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@Data
@ApiModel(value = "订单对账异常DTO")
public class OrderReconErrDto {

    /**
     * 费项类型
     * 00-平台服务费、01-商户退款备付金、02-资方放款、03-营销放款、04-退商户、05-退资方、06-退营销、07-通道手续费
     */
    @ApiModelProperty(value="费项类型")
    private String feeType;

    /**
     * 异常类型
     * 01-通道单边、02-平台单边、03-金额不一、04-状态不符、05-通道多单
     */
    @ApiModelProperty(value="异常类型")
    private String exceType;

    /**
     * 异常描述
     */
    @ApiModelProperty(value="异常描述")
    private String exceMsg;

    /**
     * 异常明细
     */
    @ApiModelProperty(value="异常明细")
    private List<OrderReconErrDtl> orderReconErrDtl;

}
