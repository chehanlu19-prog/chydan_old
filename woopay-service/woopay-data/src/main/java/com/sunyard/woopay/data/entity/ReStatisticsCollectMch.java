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
 * 商户账务汇总统计数据表
 *
 * @author pigx code generator
 * @date 2022-04-08 16:57:12
 */
@Data
@TableName("re_statistics_collect_mch")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商户账务汇总统计数据表")
public class ReStatisticsCollectMch extends Model<ReStatisticsCollectMch> {

    private static final long serialVersionUID = 1L;

    /**
     * collectDataId
     */
    @TableId
    @ApiModelProperty(value="collectDataId")
    private String collectDataId;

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
     * 交易总笔数
     */
    @ApiModelProperty(value="交易总笔数")
    private String payCnt;

    /**
     * 交易总金额
     */
    @ApiModelProperty(value="交易总金额")
    private BigDecimal payAmt;

    /**
     * 商家退款总笔数
     */
    @ApiModelProperty(value="商家退款总笔数")
    private String refundCnt;

    /**
     * 商家退款总金额
     */
    @ApiModelProperty(value="商家退款总金额")
    private BigDecimal refundAmt;

    /**
     * 商家优惠总笔数
     */
    @ApiModelProperty(value="商家优惠总笔数")
    private String mktCnt;

    /**
     * 商家优惠总金额
     */
    @ApiModelProperty(value="商家优惠总金额")
    private BigDecimal mktAmt;

    /**
     * 商家实收总金额
     */
    @ApiModelProperty(value="商家实收总金额")
    private BigDecimal actualAmt;

    /**
     * 商家实收净额
     */
    @ApiModelProperty(value="商家实收净额")
    private BigDecimal actualNetAmt;

    /**
     * 结算总金额
     */
    @ApiModelProperty(value="结算总金额")
    private BigDecimal settleAmt;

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
