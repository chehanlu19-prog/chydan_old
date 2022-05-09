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
 * 商户明细看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Data
@TableName("databoard_mch_detail")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "商户明细看板")
public class DataboardMchDetail extends Model<DataboardMchDetail> {

    private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private Long id;

    /**
     * 商户编号
     */
    @ApiModelProperty(value="商户编号")
    private String merchantId;

    /**
     * 商户名称
     */
    @ApiModelProperty(value="商户名称")
    private String merchantName;

    /**
     * 商户主体名称
     */
    @ApiModelProperty(value="商户主体名称")
    private String merchantMainName;

    /**
     * 服务费费率
     */
    @ApiModelProperty(value="服务费费率")
    private String serviceFee;

    /**
     * 返佣费率
     */
    @ApiModelProperty(value="返佣费率")
    private String rakeBakeFee;

    /**
     * 服务费收入
     */
    @ApiModelProperty(value="服务费收入")
    private BigDecimal serviceFeeIncome;

    /**
     * 商户交易订单数
     */
    @ApiModelProperty(value="商户交易订单数")
    private Integer payOrderNum;

    /**
     * 商户交易金额
     */
    @ApiModelProperty(value="商户交易金额")
    private BigDecimal payTotalAmt;

    /**
     * 交易客户数
     */
    @ApiModelProperty(value="交易客户数")
    private Integer payCustNum;

    /**
     * 商户退款订单数
     */
    @ApiModelProperty(value="商户退款订单数")
    private Integer refundOrderNum;

    /**
     * 商户退款金额
     */
    @ApiModelProperty(value="商户退款金额")
    private BigDecimal refundTotalAmt;

    /**
     * 商户线上订单数
     */
    @ApiModelProperty(value="商户线上订单数")
    private Integer onlineOrderNum;

    /**
     * 商户门店订单数
     */
    @ApiModelProperty(value="商户门店订单数")
    private Integer storeOrderNum;

    /**
     * 商户门店动销数
     */
    @ApiModelProperty(value="商户门店动销数")
    private Integer storeMovepinNum;

    /**
     * 商户逾期AR回购未偿金额
     */
    @ApiModelProperty(value="商户逾期AR回购未偿金额")
    private BigDecimal mchOvdOrderAmt;

	/**
	 * 可用额度
	 */
	@ApiModelProperty(value="可用额度")
	private BigDecimal usableQuota;

	/**
	 * 授信额度
	 */
	@ApiModelProperty(value="授信额度")
	private BigDecimal defaultQuota;

	/**
	 * 商户额度有效期
	 */
	@ApiModelProperty(value="商户额度有效期")
	private LocalDateTime invalidTime;

	/**
	 * 商户信息日期
	 */
	@ApiModelProperty(value="商户信息日期")
	private LocalDateTime mchDetailDate;

    /**
     * 创建日期
     */
    @ApiModelProperty(value="创建日期")
    private LocalDateTime createdTime;

    /**
     * 更新日期
     */
    @ApiModelProperty(value="更新日期")
    private LocalDateTime updatedTime;

}
