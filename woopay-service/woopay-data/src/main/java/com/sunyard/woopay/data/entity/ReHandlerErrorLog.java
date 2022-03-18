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
 * 异常差错处理记录表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@Data
@TableName("re_handler_error_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "异常差错处理记录表")
public class ReHandlerErrorLog extends Model<ReHandlerErrorLog> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String handlerId;

    /**
     * 对账日期
     */
    @ApiModelProperty(value="对账日期")
    private String reconDate;

    /**
     * 对账场景
     */
    @ApiModelProperty(value="对账场景")
    private String reconScenes;

    /**
     * 订单号
     */
    @ApiModelProperty(value="订单号")
    private String orderId;

    /**
     * 通道流水编号
     */
    @ApiModelProperty(value="通道流水编号")
    private String galleryOrderId;

    /**
     * 订单类型
     */
    @ApiModelProperty(value="订单类型")
    private String orderType;

    /**
     * 交易金额
     */
    @ApiModelProperty(value="交易金额")
    private BigDecimal txnAmt;

    /**
     * 订单标题
     */
    @ApiModelProperty(value="订单标题")
    private String subject;

    /**
     * 交易状态
     */
    @ApiModelProperty(value="交易状态")
    private String txnStatus;

    /**
     * 处理方式
     */
    @ApiModelProperty(value="处理方式")
    private String handlerMethod;

    /**
     * 处理结果
     */
    @ApiModelProperty(value="处理结果")
    private String handlerResult;

    /**
     * 处理人
     */
    @ApiModelProperty(value="处理人")
    private String handlerUser;

    /**
     * 处理描述
     */
    @ApiModelProperty(value="处理描述")
    private String handlerMsg;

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

}
