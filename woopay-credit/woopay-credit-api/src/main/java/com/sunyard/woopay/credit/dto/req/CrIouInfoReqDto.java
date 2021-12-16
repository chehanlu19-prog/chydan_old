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

package com.sunyard.woopay.credit.dto.req;

import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 借据信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:25
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "借据信息表")
public class CrIouInfoReqDto implements Serializable {

    /**
     * 借据号
     */
    @TableId
    @ApiModelProperty(value="借据号")
    private String iouId;
    /**
     * 客户编号
     */
    @ApiModelProperty(value="客户编号")
    private String customerId;
    /**
     * 客户名称
     */
    @ApiModelProperty(value="客户名称")
    private String customerName;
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
     * 收单通道编号
     */
    @ApiModelProperty(value="收单通道编号")
    private String galleryId;
    /**
     * 收单通道名称
     */
    @ApiModelProperty(value="收单通道名称")
    private String galleryName;
    /**
     * 借款日期
     */
    @ApiModelProperty(value="借款日期")
    private LocalDateTime[] borrowDate;

	/**
	 * 借款日期
	 */
	@ApiModelProperty(value="借款日期")
	private LocalDateTime startBorrowDate;

	/**
	 * 借款日期
	 */
	@ApiModelProperty(value="借款日期")
	private LocalDateTime endBorrowDate;
    /**
     * 借款金额
     */
    @ApiModelProperty(value="借款金额")
    private BigDecimal borrowAmt;
    /**
     * 逾期总额
     */
    @ApiModelProperty(value="逾期总额")
    private BigDecimal overdueTotalAmt;
    /**
     * 币种
     */
    @ApiModelProperty(value="币种")
    private String currency;
    /**
     * 放款日期
     */
    @ApiModelProperty(value="放款日期")
    private LocalDateTime loanDate;
    /**
     * 借据状态
     */
    @ApiModelProperty(value="借据状态")
    private String billStatus;
    /**
     * 记账状态
     */
    @ApiModelProperty(value="记账状态")
    private String acctStatus;
    /**
     * 还款金额
     */
    @ApiModelProperty(value="还款金额")
    private BigDecimal repayAmt;
    /**
     * 还款次数
     */
    @ApiModelProperty(value="还款次数")
    private int repayNum;
	/**
	 * 还款总期数
	 */
	@ApiModelProperty(value="还款总期数")
	private int repayTotalNum;
    /**
     * 用途
     */
    @ApiModelProperty(value="用途")
    private String purpose;
    /**
     * 备用字段
     */
    @ApiModelProperty(value="备用字段")
    private String remark;
    /**
     * 计划还款开始时间
     */
    @ApiModelProperty(value="计划还款开始时间")
    private LocalDateTime planRepayStartTime;
    /**
     * 计划还款结束时间
     */
    @ApiModelProperty(value="计划还款结束时间")
    private LocalDateTime planRepayEndTime;
    /**
     * 实际还款开始时间
     */
    @ApiModelProperty(value="实际还款开始时间")
    private LocalDateTime actualRepayStartTime;
    /**
     * 实际还款结束时间
     */
    @ApiModelProperty(value="实际还款结束时间")
    private LocalDateTime actualRepayEndTime;
    /**
     * 支付订单编号
     */
    @ApiModelProperty(value="支付订单编号")
    private String payOrderNo;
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
    /**
     * 删除标记
     */
    @ApiModelProperty(value="删除标记")
    private String deleteFlag;
    }
