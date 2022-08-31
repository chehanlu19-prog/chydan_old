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

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现充值通道流水表
 *
 * @author hwx
 * @date 2022-08-31 14:08:21
 */
@Data
@TableName("capital_log_gallery")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "提现充值通道流水表")
public class CapitalLogGallery extends Model<CapitalLogGallery> {

    private static final long serialVersionUID = 1L;

    /**
     * 流水号
     */
    @TableId
    @ApiModelProperty(value="流水号")
    private String tradeNo;

    /**
     * 用户id
     */
    @ApiModelProperty(value="用户id")
    private String userId;

    /**
     * 用户类型
     */
    @ApiModelProperty(value="用户类型")
    private String userType;

	/**
	 * 通道编号
	 */
	@ApiModelProperty(value="通道编号")
	private String galleryId;


    /**
     * 订单类别
     */
    @ApiModelProperty(value="交易类型 RECHARGE充值 WITHDRAWAL提现")
    private String tradeType;

    /**
     * 付款方账号 通道用户号
     */
    @ApiModelProperty(value="付款方账号 通道用户号")
    private String payerAcctNo;

    /**
     * 付款方户名
     */
    @ApiModelProperty(value="付款方户名")
    private String payerName;

    /**
     * 收款方账号 通道用户号
     */
    @ApiModelProperty(value="收款方账号 通道用户号")
    private String payeeAcctNo;

    /**
     * 收款方户名
     */
    @ApiModelProperty(value="收款方户名")
    private String payeeName;

    /**
     * 扩展信息
     */
    @ApiModelProperty(value="扩展信息")
    private Object extInfo;


    /**
     * 交易金额
     */
    @ApiModelProperty(value="交易金额")
    private BigDecimal amount;


    /**
     * 交易状态
     */
    @ApiModelProperty(value="交易状态")
    private String trxStatus;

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
     * 交易完成时间
     */
    @ApiModelProperty(value="交易完成时间")
    private LocalDateTime respTime;

    /**
     * 响应扩展信息
     */
    @ApiModelProperty(value="响应扩展信息")
    private Object extRespInfo;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 最后更新时间
     */
    @ApiModelProperty(value="最后更新时间")
    private LocalDateTime updatedTime;


}
