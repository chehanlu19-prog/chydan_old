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
import java.time.LocalDateTime;

/**
 * 平台账务统计数据表
 *
 * @author pigx code generator
 * @date 2022-04-08 13:48:47
 */
@Data
@TableName("re_statistics_plat")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "平台账务统计数据表")
public class ReStatisticsPlat extends Model<ReStatisticsPlat> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String platDataId;

    /**
     * 机构号
     */
    @ApiModelProperty(value="机构号")
    private String organId;

    /**
     * 账单日期
     */
    @ApiModelProperty(value="账单日期")
    private String billDate;

    /**
     * 平台收入
     */
    @ApiModelProperty(value="平台收入")
    private BigDecimal platRecvAmt;

    /**
     * 平台支出
     */
    @ApiModelProperty(value="平台支出")
    private BigDecimal platOutAmt;

    /**
     * 资方垫支金额
     */
    @ApiModelProperty(value="资方垫支金额")
    private BigDecimal funderPayAmt;

    /**
     * 首付用户实付金额
     */
    @ApiModelProperty(value="首付用户实付金额")
    private BigDecimal onePayAmt;

    /**
     * 尾款用户实付金额
     */
    @ApiModelProperty(value="尾款用户实付金额")
    private BigDecimal repayPayAmt;

    /**
     * 退款订单笔数
     */
    @ApiModelProperty(value="退款订单笔数")
    private String refundOrderCnt;

    /**
     * 退款流水笔数
     */
    @ApiModelProperty(value="退款流水笔数")
    private String refundSerialCnt;

    /**
     * 首付退款金额
     */
    @ApiModelProperty(value="首付退款金额")
    private BigDecimal oneRefundAmt;

    /**
     * 尾款退款金额
     */
    @ApiModelProperty(value="尾款退款金额")
    private BigDecimal repayRefundAmt;

    /**
     * 收单手续费退款金额
     */
    @ApiModelProperty(value="收单手续费退款金额")
    private BigDecimal acqRefundFee;

    /**
     * 收单手续费支付金额
     */
    @ApiModelProperty(value="收单手续费支付金额")
    private BigDecimal acqPayFee;

    /**
     * 中金通道费退款金额
     */
    @ApiModelProperty(value="中金通道费退款金额")
    private BigDecimal galleryRefundFee;

    /**
     * 中金通道费支付金额
     */
    @ApiModelProperty(value="中金通道费支付金额")
    private BigDecimal galleryPayFee;

    /**
     * 平台服务费
     */
    @ApiModelProperty(value="平台服务费")
    private BigDecimal platFeeAmt;

    /**
     * 平台营销金额
     */
    @ApiModelProperty(value="平台营销金额")
    private BigDecimal platMktAmt;

    /**
     * 应收金额
     */
    @ApiModelProperty(value="应收金额")
    private BigDecimal recvAmt;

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
