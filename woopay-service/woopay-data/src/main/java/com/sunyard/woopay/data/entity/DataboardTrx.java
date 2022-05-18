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
 * 交易看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Data
@TableName("databoard_trx")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "交易看板")
public class DataboardTrx extends Model<DataboardTrx> {

    private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private Long id;

    /**
     * 首付订单数
     */
    @ApiModelProperty(value="首付订单数")
    private Integer payOrderNum;

    /**
     * 首付订单人数
     */
    @ApiModelProperty(value="首付订单人数")
    private Integer payCustNum;

    /**
     * 交易总金额
     */
    @ApiModelProperty(value="交易总金额")
    private BigDecimal trxTotalAmt;

    /**
     * 动销商户数
     */
    @ApiModelProperty(value="动销商户数")
    private Integer movepinContractorNum;

    /**
     * 尾款订单数
     */
    @ApiModelProperty(value="尾款订单数")
    private Integer balpmtOrderNum;

    /**
     * 尾款订单人数
     */
    @ApiModelProperty(value="尾款订单人数")
    private Integer balpmtCustNum;

    /**
     * 交易退款总金额
     */
    @ApiModelProperty(value="交易退款总金额")
    private BigDecimal refundTotalAmt;

    /**
     * 首付退款总金额
     */
    @ApiModelProperty(value="首付退款总金额")
    private BigDecimal payRefundAmt;

    /**
     * 尾款退款总金额
     */
    @ApiModelProperty(value="尾款退款总金额")
    private BigDecimal balpmtRefundAmt;

    /**
     * 新授信用户交易订单数
     */
    @ApiModelProperty(value="新授信用户交易订单数")
    private Integer newCustOrderNum;

    /**
     * 交易日期
     */
    @ApiModelProperty(value="交易日期")
    private LocalDateTime trxDate;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

}
