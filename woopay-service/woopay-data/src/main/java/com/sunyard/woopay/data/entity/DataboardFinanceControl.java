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
 * 金融监控看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Data
@TableName("databoard_finance_control")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "金融监控看板")
public class DataboardFinanceControl extends Model<DataboardFinanceControl> {

    private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
    @TableId
    @ApiModelProperty(value="编号")
    private Long id;

    /**
     * 资方编号
     */
    @ApiModelProperty(value="资方编号")
    private String funderId;

    /**
     * 资方名称
     */
    @ApiModelProperty(value="资方名称")
    private String funderName;

    /**
     * 放款总金额
     */
    @ApiModelProperty(value="放款总金额")
    private BigDecimal loanTotalAmt;

    /**
     * 回款总金额
     */
    @ApiModelProperty(value="回款总金额")
    private BigDecimal returnTotalAmt;

    /**
     * 在贷余额
     */
    @ApiModelProperty(value="在贷余额")
    private BigDecimal onloanTotalAmt;

    /**
     * 提前还款订单数
     */
    @ApiModelProperty(value="提前还款订单数")
    private Integer prepayOrderNum;

    /**
     * 提前还款订单人数
     */
    @ApiModelProperty(value="提前还款订单人数")
    private Integer prepayCustNum;

    /**
     * 当日提前清账数
     */
    @ApiModelProperty(value="当日提前清账数")
    private Integer todayEarlyclearNum;

	/**
	 * 当日提前清账人数
	 */
	@ApiModelProperty(value="当日提前清账人数")
	private Integer todayEarlyclearCustNum;

	/**
	 * 累计提前清账数
	 */
	@ApiModelProperty(value="累计提前清账数")
	private Integer cusumEarlyclearNum;

    /**
     * 逾期订单数
     */
    @ApiModelProperty(value="逾期订单数")
    private Integer ovdOrderNum;

    /**
     * 逾期订单人数
     */
    @ApiModelProperty(value="逾期订单人数")
    private Integer ovdCustNum;

    /**
     * 逾期总金额
     */
    @ApiModelProperty(value="逾期总金额")
    private BigDecimal ovdTotalAmt;

	/**
	 * 当日在逾期状态订单数
	 */
	@ApiModelProperty(value="当日在逾期状态订单数")
	private Integer todayOvdOrderNum;

	/**
	 * 累计逾期总金额
	 */
	@ApiModelProperty(value="累计逾期总金额")
	private BigDecimal cusumOverdueAmt;

    /**
     * 当日逾期还款订单数
     */
    @ApiModelProperty(value="当日逾期还款订单数")
    private Integer ovdRepayOrderNum;

    /**
     * 当日逾期还款订单人数
     */
    @ApiModelProperty(value="当日逾期还款订单人数")
    private Integer ovdRepayCustNum;

    /**
     * 当日逾期还款金额
     */
    @ApiModelProperty(value="当日逾期还款金额")
    private BigDecimal ovdRepayAmt;

	/**
	 * 当日需回购金额
	 */
	@ApiModelProperty(value="当日需回购金额")
	private BigDecimal todayBuybackAmt;

	/**
	 * 累计逾期回购总金额
	 */
	@ApiModelProperty(value="累计逾期回购总金额")
	private BigDecimal cusumBuybackAmt;

	/**
	 * 累计放款金额
	 */
	@ApiModelProperty(value="累计放款金额")
	private BigDecimal cusumLoanAmt;

	/**
	 * 处于逾期状态总金额
	 */
	@ApiModelProperty(value="处于逾期状态总金额")
	private BigDecimal overdueStatusAmt;

    /**
     * 金融监控日期
     */
    @ApiModelProperty(value="金融监控日期")
    private LocalDateTime financeControlDate;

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
