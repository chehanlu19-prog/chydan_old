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
 * 累计看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Data
@TableName("databoard_cusum")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "累计看板")
public class DataboardCusum extends Model<DataboardCusum> {

    private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private Long id;

    /**
     * 累计订单数
     */
    @ApiModelProperty(value="累计订单数")
    private Integer cusumOrderNum;

    /**
     * 累计下单人数
     */
    @ApiModelProperty(value="累计下单人数")
    private Integer cusumCustNum;

    /**
     * 累计授信成功用户数
     */
    @ApiModelProperty(value="累计授信成功用户数")
    private Integer cusumCreditSuccNum;

    /**
     * 累计交易总金额
     */
    @ApiModelProperty(value="累计交易总金额")
    private BigDecimal cusumGmv;

    /**
     * 累计签约商户数
     */
    @ApiModelProperty(value="累计签约商户数")
    private Integer cusumContractorNum;

    /**
     * 累计逾期订单数
     */
    @ApiModelProperty(value="累计逾期订单数")
    private Integer cusumOvdOrderNum;

	/**
	 * 累计逾期总金额
	 */
	@ApiModelProperty(value="累计逾期总金额")
	private BigDecimal cusumOverdueAmt;

    /**
     * 累计曾违约用户数
     */
    @ApiModelProperty(value="累计曾违约用户数")
    private Integer cusumDefCustNum;

    /**
     * 累计提前清账率
     */
    @ApiModelProperty(value="累计提前清账率")
    private Integer cusumEarlyclearNum;

	/**
	 * 当日在逾期状态订单数
	 */
	@ApiModelProperty(value="当日在逾期状态订单数")
	private Integer todayOvdOrderNum;

    /**
     * 累计服务费收入
     */
    @ApiModelProperty(value="累计服务费收入")
    private BigDecimal cusumServiceFee;

    /**
     * 累计全平台订单数
     */
    @ApiModelProperty(value="累计全平台订单数")
    private Integer cusumTotalOrderNum;

    /**
     * 累计全平台下单人数
     */
    @ApiModelProperty(value="累计全平台下单人数")
    private Integer cusumTotalCustNum;

    /**
     * 累计全平台交易总金额
     */
    @ApiModelProperty(value="累计全平台交易总金额")
    private BigDecimal cusumTotalGmv;

    /**
     * 累计日期
     */
    @ApiModelProperty(value="累计日期")
    private LocalDateTime cusumDate;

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
