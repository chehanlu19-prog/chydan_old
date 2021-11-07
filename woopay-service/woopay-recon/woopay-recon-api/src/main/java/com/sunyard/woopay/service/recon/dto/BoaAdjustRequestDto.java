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

import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 对账结果明细表
 *
 * @author daoq.c
 * @date 2021-05-20 16:06:58
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "调账请求DTO")
public class BoaAdjustRequestDto implements Serializable {

    /**
     * 主键ID
     */
    @TableId
    @ApiModelProperty(value="主键ID")
    private String id;

    /**
     * 事件编号
     */
    @ApiModelProperty(value="事件编号")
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
     * 订单类型
     */
    @ApiModelProperty(value="订单类型：01-支付 02-退款")
    private String orderType;

    /**
     * 处理方式
     */
    @ApiModelProperty(value="处理方式：01-勾兑 02-退款")
    private String handlerDesc;

}
