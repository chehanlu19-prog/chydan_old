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
 * 订单调整记录表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:44
 */
@Data
@TableName("order_log_adjust")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "订单调整记录表")
public class OrderLogAdjust extends Model<OrderLogAdjust> {
private static final long serialVersionUID = 1L;

    /**
     * 订单调整编号
     */
    @TableId
    @ApiModelProperty(value="订单调整编号")
    private String adjustId;
    /**
     * 所属订单编号
     */
    @ApiModelProperty(value="所属订单编号")
    private String orderId;
    /**
     * 调整流水源
     */
    @ApiModelProperty(value="调整流水源")
    private String adjustSource;
    /**
     * 调整流水编号
     */
    @ApiModelProperty(value="调整流水编号")
    private String adjustMktId;
    /**
     * 调整流水调整值
     */
    @ApiModelProperty(value="调整流水调整值")
    private String adjustMktAmt;
    /**
     * 调整流水状态
     */
    @ApiModelProperty(value="调整流水状态")
    private String adjustMktStatus;
    /**
     * 调整金额
     */
    @ApiModelProperty(value="调整金额")
    private BigDecimal adjustAmt;
    /**
     * 调整状态
     */
    @ApiModelProperty(value="调整状态")
    private String adjustAcctStatus;
    /**
     * 调整方向
     */
    @ApiModelProperty(value="调整方向")
    private String adjustDrctn;
	/**
	 * 出账账簿号
	 */
	@ApiModelProperty(value="出账账簿号")
	private String outAcctNo;
    /**
     * 币种
     */
    @ApiModelProperty(value="币种")
    private String currency;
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
