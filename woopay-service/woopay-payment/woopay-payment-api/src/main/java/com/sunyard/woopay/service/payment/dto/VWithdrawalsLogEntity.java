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

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.sunyard.woopay.service.payment.converter.StatusConverter;
import com.sunyard.woopay.service.payment.converter.TypeConverter;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 提现流水表
 *
 * @author pigx code generator
 * @date 2021-04-01 16:55:31
 */
@Data
public class VWithdrawalsLogEntity {

    /**
     * 主键
     */
    @ExcelIgnore
    private String withdrawalsId;

    /**
     * 业务系统编号
     */
    @ColumnWidth(30)
    @ExcelProperty("业务系统编号") // 定义列名称
    private String bizSysId;

    @ColumnWidth(30)
    @ExcelProperty("请求提现订单号") // 定义列名称
    private String reqWithdrawalsId;

    /**
     * 用户号
     */
    @ColumnWidth(20)
    @ExcelProperty("用户号") // 定义列名称
    private String bizUsrId;
    /**
     * 电子账簿 ID
     */
    @ColumnWidth(30)
    @ExcelProperty("电子账簿ID") // 定义列名称
    private String balanceAcctId;

    /**
     * 业务类型
     */
    @ColumnWidth(20)
    @ExcelProperty(value = "业务类型",converter = TypeConverter.class) // 定义列名称
    private String businessType;

    /**
     * 交易金额
     */
    @ColumnWidth(20)
    @ExcelProperty("交易金额") // 定义列名称
    private BigDecimal amount;

    @ColumnWidth(20)
    @ExcelProperty("手续费") // 定义列名称
    private BigDecimal feeAmount;

    /**
     * 状态
     */
    @ColumnWidth(20)
    @ExcelProperty(value = "提现状态",converter = StatusConverter.class) // 定义列名称
    private String status;

    @ColumnWidth(30)
    @ExcelProperty(value = "银行账户信息")
    private Object bankAcctInfo;

    /**
     * 返回数据
     */
    @ExcelIgnore
    private Object refBackData;

    /**
     * 返回订单号
     */
    @ColumnWidth(30)
    @ExcelProperty("返回订单号") // 定义列名称
    private String refBackId;

    /**
     * 错误码
     */
    @ExcelProperty("错误码") // 定义列名称
    private String errCode;

    /**
     * 错误信息
     */
    @ColumnWidth(20)
    @ExcelProperty("错误信息") // 定义列名称
    private String errMessage;

    /**
     * 自定义参数
     */
    @ExcelIgnore
    private Object metadata;

    /**
     * 创建时间
     */
    @ExcelIgnore
    private String createdTime;
    /**
     * 更新时间
     */
    @ExcelIgnore
    private String updatedTime;

    @ColumnWidth(20)
    @ExcelProperty(value = "提现日期") // 定义列名称
    private String txnDate;

    /**
     * 查询标识：0-否 1-是
     */
    @ExcelIgnore
    private String queryFlag;
    /**
     * 通知标识：0-未通知 1-已通知
     */
    @ExcelIgnore
    private String notifyFlag;




}
