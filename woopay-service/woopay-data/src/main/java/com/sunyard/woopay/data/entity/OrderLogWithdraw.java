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
 * 提现订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-22 16:05:11
 */
@Data
@TableName("order_log_withdraw")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "提现订单流水表")
public class OrderLogWithdraw extends Model<OrderLogWithdraw> {
private static final long serialVersionUID = 1L;

    /**
     * 订单编号
     */
    @TableId
    @ApiModelProperty(value="订单编号")
    private String orderId;
    /**
     * 外部订单编号
     */
    @ApiModelProperty(value="外部订单编号")
    private String outOrderId;
    /**
     * 请求时间
     */
    @ApiModelProperty(value="请求时间")
    private LocalDateTime requestTime;
    /**
     * 支付场景
     */
    @ApiModelProperty(value="支付场景")
    private String bizScenes;
    /**
     * 所属源类型
     */
    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;
    /**
     * 做属源编号
     */
    @ApiModelProperty(value="做属源编号")
    private String blngSrcId;
    /**
     * 账簿号
     */
    @ApiModelProperty(value="账簿号")
    private String acctNo;
    /**
     * 提现金额
     */
    @ApiModelProperty(value="提现金额")
    private BigDecimal amt;
    /**
     * 银行收款账户编号
     */
    @ApiModelProperty(value="银行收款账户编号")
    private String bkAcctId;
    /**
     * 币种
     */
    @ApiModelProperty(value="币种")
    private String currency;
    /**
     * 订单状态
     */
    @ApiModelProperty(value="订单状态")
    private String orderStatus;
    /**
     * 订单状态备注
     */
    @ApiModelProperty(value="订单状态备注")
    private String orderStatusDesc;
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
     * 对账状态
     */
    @ApiModelProperty(value="对账状态")
    private String reconStatus;
    /**
     * 对账日期
     */
    @ApiModelProperty(value="对账日期")
    private String reconDate;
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
    /**
     * 删除标记
     */
    @ApiModelProperty(value="删除标记")
    private String deletedFlag;
    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private Object remark;
    /**
     * 备用1
     */
    @ApiModelProperty(value="备用1")
    private String reserve1;
    /**
     * 备用2
     */
    @ApiModelProperty(value="备用2")
    private String reserve2;
    /**
     * 备用3
     */
    @ApiModelProperty(value="备用3")
    private String reserve3;
    /**
     * 备用4
     */
    @ApiModelProperty(value="备用4")
    private Object reserve4;
    }
