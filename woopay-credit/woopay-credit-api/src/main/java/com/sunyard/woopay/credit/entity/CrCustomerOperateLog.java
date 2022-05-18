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

package com.sunyard.woopay.credit.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 客户操作流水表
 *
 * @author pigx code generator
 * @date 2022-03-07 10:57:03
 */
@Data
@TableName("cr_customer_operate_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "客户操作流水表")
public class CrCustomerOperateLog extends Model<CrCustomerOperateLog> {

    private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private Long id;

    /**
     * 操作流水编号
     */
    @ApiModelProperty(value="操作流水编号")
    private String operateId;

    /**
     * 客户号
     */
    @ApiModelProperty(value="客户号")
    private String customerId;

    /**
     * 订单编号
     */
    @ApiModelProperty(value="订单编号")
    private String orderId;

    /**
     * 调用方向 00小程序调支付 01支付调风控 02富盛调拆蛋 03拆蛋调富盛
     */
    @ApiModelProperty(value="调用方向 00小程序调支付 01支付调风控 02富盛调拆蛋 03拆蛋调富盛")
    private String invokeDrctn;

    /**
     * 调用类型 00实名认证 01人脸识别 02全额付 03四次付主动 04四次付被动 05保证金变动通知
     */
    @ApiModelProperty(value="调用类型 00实名认证 01人脸识别 02全额付 03四次付主动 04四次付被动 05保证金变动通知")
    private String invokeType;

    /**
     * 请求头信息
     */
	@TableField(typeHandler = JacksonTypeHandler.class)
    @ApiModelProperty(value="请求头信息")
    private Object headInfo;

    /**
     * 请求信息
     */
	@TableField(typeHandler = JacksonTypeHandler.class)
    @ApiModelProperty(value="请求信息")
    private Object reqInfo;

    /**
     * 响应信息
     */
	@TableField(typeHandler = JacksonTypeHandler.class)
    @ApiModelProperty(value="响应信息")
    private Object respInfo;

    /**
     * 调用状态 01成功 00失败
     */
    @ApiModelProperty(value="调用状态 01成功 00失败")
    private String invokeStatus;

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
     * 修改时间
     */
    @ApiModelProperty(value="修改时间")
    private LocalDateTime updatedTime;

}
