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

package com.sunyard.woopay.service.account.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.account.entity.VAcctRechargeLog;

import java.util.List;

/**
 * 虚拟账务充值流水表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:05
 */
public interface VAcctRechargeLogService extends IService<VAcctRechargeLog> {

    /**
     * 创建支付充值流水
     * @param vAcctRechargeLog
     * @return
     */
    void saveRechargeLog(VAcctRechargeLog vAcctRechargeLog);

    /**
     * 更新支付充值流水
     * @param vAcctRechargeLog
     * @return
     */
    void updateRechargeLog(VAcctRechargeLog vAcctRechargeLog);

    /**
     * 查询未进行手续费分账的交易
     * @param arrivalFlag
     * @return
     */
    List<VAcctRechargeLog> findAll(String arrivalFlag);

    List<VAcctRechargeLog> findNotAllocationAll(String arrivalFlag);

    /**
     * 查询当前系统日前之前，资金未到账的记账流水
     * @param arrivalDate
     * @return
     */
    List<VAcctRechargeLog> findNotArrival(String arrivalDate);

    /**
     * 更新退款金额、退款笔数
     * @param vAcctRechargeLog
     */
    void updateRefundResult(VAcctRechargeLog vAcctRechargeLog);
}
