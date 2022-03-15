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
 * 商户账务统计数据表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@Data
@TableName("re_statistics_mch")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商户账务统计数据表")
public class ReStatisticsMch extends Model<ReStatisticsMch> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String mchDataId;

    /**
     * 机构号
     */
    @ApiModelProperty(value="机构号")
    private String organId;

    /**
     * 对账日期
     */
    @ApiModelProperty(value="对账日期")
    private String billDate;

	/**
	 * 平台服务费
	 */
	@ApiModelProperty(value="订单总金额")
	private BigDecimal orderSumAmt;

    /**
     * 平台服务费
     */
    @ApiModelProperty(value="平台服务费")
    private BigDecimal platFeeAmt;

    /**
     * 通道手续费
     */
    @ApiModelProperty(value="通道手续费")
    private BigDecimal galleryFeeAmt;

    /**
     * 商家到账金额
     */
    @ApiModelProperty(value="商家到账金额")
    private BigDecimal actualAmt;

    /**
     * 资金方垫资金额
     */
    @ApiModelProperty(value="资金方垫资金额")
    private BigDecimal funderPayAmt;

    /**
     * 退款金额
     */
    @ApiModelProperty(value="退款金额")
    private BigDecimal refundAmt;

    /**
     * 营销金额
     */
    @ApiModelProperty(value="营销金额")
    private BigDecimal mktAmt;

    /**
     * 在途退款
     */
    @ApiModelProperty(value="在途退款")
    private BigDecimal pendAmt;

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
