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

package com.sunyard.woopay.service.payment.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现流水表
 *
 * @author pigx code generator
 * @date 2021-04-01 16:55:31
 */
@Data
public class VWithdrawalsLogDto {

    /**
     * 主键
     */
    private String withdrawalsId;
    /**
     * 业务系统编号
     */
    private String bizSysId;
    /**
     * 用户号
     */
    private String bizUsrId;
    /**
     * 电子账簿 ID
     */
    private String balanceAcctId;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 交易金额
     */
    private BigDecimal amount;
    /**
     * 业务参数
     */
    private Object businessParams;
    /**
     * 状态
     */
    private String status;
    /**
     * 返回数据
     */
    private Object refBackData;
    /**
     * 返回订单号
     */
    private String refBackId;
    /**
     * 错误码
     */
    private String errCode;
    /**
     * 错误信息
     */
    private String errMessage;
    /**
     * 自定义参数
     */
    private Object metadata;
    /**
     * 创建时间
     */
    private String[] createdTime;
    /**
     * 更新时间
     */
    private LocalDateTime updatedTime;

    private String reqWithdrawalsId;
    }
