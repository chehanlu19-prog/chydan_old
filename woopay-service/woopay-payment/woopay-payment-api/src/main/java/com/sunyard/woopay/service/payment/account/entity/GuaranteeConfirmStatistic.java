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

package com.sunyard.woopay.service.payment.account.entity;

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
 * 担保结算统计
 *
 * @author pigx code generator
 * @date 2021-07-13 17:07:47
 */
@Data
@TableName("guarantee_confirm_statistic")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "担保结算统计")
public class GuaranteeConfirmStatistic extends Model<GuaranteeConfirmStatistic> {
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
     * 收款用户
     */
    @ApiModelProperty(value="收款用户")
    private String bizUsrId;
    /**
     * 担保结算笔数
     */
    @ApiModelProperty(value="担保结算笔数")
    private Integer confirmNum;
    /**
     * 担保结算金额
     */
    @ApiModelProperty(value="担保结算金额")
    private BigDecimal confirmAmt;
    /**
     * 统计时间
     */
    @ApiModelProperty(value="统计时间")
    private LocalDateTime statisticsTime;
    /**
     * 记账日期
     */
    @ApiModelProperty(value="记账日期")
    private String acctDate;
    /**
     * 成功笔数
     */
    @ApiModelProperty(value="成功笔数")
    private Integer confirmNumSucc;
    /**
     * 成功金额
     */
    @ApiModelProperty(value="成功金额")
    private BigDecimal confirmAmtSucc;
    }

