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

package com.sunyard.woopay.data.po;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:53
 */
@Data
public class OrderLogRefundPo extends OrderLogRefund {

    /**
     * 总订单调整金额
     */
    @ApiModelProperty(value = "总订单调整金额")
    private BigDecimal orderSumAjustAmt;

    /**
     * 当前订单调整金额
     */
    @ApiModelProperty(value = "当前订单调整金额")
    private BigDecimal orderPayAjustAmt;

    /**
     * 资金方垫资金额
     */
    @ApiModelProperty(value = "资金方垫资金额")
    private BigDecimal funderPayAmt;

    /**
     * 资金方垫资状态
     */
    @ApiModelProperty(value = "资金方垫资状态")
    private String funderPayStatus;
}
