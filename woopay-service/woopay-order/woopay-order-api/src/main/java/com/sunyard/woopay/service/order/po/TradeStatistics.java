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

package com.sunyard.woopay.service.order.po;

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
 * 交易统计
 *
 * @author wd
 * @date 2021-05-18 15:07:56
 */
@Data
@TableName("trade_statistics")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "交易统计")
public class TradeStatistics extends Model<TradeStatistics> {
private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String id;
    /**
     * 业务系统
     */
    @ApiModelProperty(value="业务系统")
    private String bizSysId;
    /**
     * 商户id
     */
    @ApiModelProperty(value="商户id")
    private String merchantId;
    /**
     * 交易日期
     */
    @ApiModelProperty(value="交易日期")
    private String tradeDate;
    /**
     * 商户交易总比数
     */
    @ApiModelProperty(value="商户交易总比数")
    private Integer mchTxnNum;
    /**
     * 商户交易总金额
     */
    @ApiModelProperty(value="商户交易总金额")
    private BigDecimal mchTxnAmt;
    /**
     * 商户成功交易笔数
     */
    @ApiModelProperty(value="商户成功交易笔数")
    private Integer mchSuccessNum;
    /**
     * 商户成功交易金额
     */
    @ApiModelProperty(value="商户成功交易金额")
    private BigDecimal mchSuccessAmt;
    /**
     * 渠道成功交易手续费
     */
    @ApiModelProperty(value="渠道成功交易手续费")
    private BigDecimal channelSuccessFeeAmt;
    /**
     * 系统成功交易手续费
     */
    @ApiModelProperty(value="系统成功交易手续费")
    private BigDecimal sysSuccessFeeAmt;
    /**
     * 商户成功交易实际到账金额
     */
    @ApiModelProperty(value="商户成功交易实际到账金额")
    private BigDecimal mchSuccessActualAmt;
	/**
	 * 退款次数
	 */
	@ApiModelProperty(value="退款次数")
	private int refCnt;
	/**
	 * 退款金额
	 */
	@ApiModelProperty(value="退款金额")
	private BigDecimal refAmt;
    /**
     * 统计时间
     */
    @ApiModelProperty(value="统计时间")
    private LocalDateTime statisticsTime;
    }
