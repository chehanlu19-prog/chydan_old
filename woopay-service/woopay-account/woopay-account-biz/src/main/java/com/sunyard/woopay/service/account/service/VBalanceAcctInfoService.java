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
import com.sunyard.woopay.service.account.dto.issue.trade.BalanceQueryIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.BalanceQueryIssueRespDto;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;

import java.util.List;

/**
 * 电子账簿信息表
 *
 * @author daoq.c
 * @date 2021-04-09 16:08:24
 */
public interface VBalanceAcctInfoService extends IService<VBalanceAcctInfo> {

    /**
     * 更新电子账簿
     * @param vBalanceAcctInfo
     */
    void update(VBalanceAcctInfo vBalanceAcctInfo);

    /**
     * 创建电子账簿
     * @param vBalanceAcctInfo
     */
    void create(VBalanceAcctInfo vBalanceAcctInfo);

    /**
     * 查询用户电子账簿
     * @param balanceQueryIssueReqDto
     * @return
     */
    List<BalanceQueryIssueRespDto> query(BalanceQueryIssueReqDto balanceQueryIssueReqDto);


    /**
     * 更新电子账簿-在途不可用余额、待分账手续费资金
     * @param vBalanceAcctInfo
     */
    void updateAddAmount(VBalanceAcctInfo vBalanceAcctInfo);

    /**
     * 更新资金到账，在途不可用余额转到可用余额v
     * @param vBalanceAcctInfo
     */
    void updateArrivalAmount(VBalanceAcctInfo vBalanceAcctInfo);

    /**
     * 手续费分账到收款商户电子账簿的可用余额中
     * @param vBalanceAcctInfo
     */
    void updateRecvAllocationAmount(VBalanceAcctInfo vBalanceAcctInfo);

    /**
     * 手续费分账，从付款商户电子账簿的手续费余额进行扣除
     * @param vBalanceAcctInfo
     */
    void updatePayAllocationAmount(VBalanceAcctInfo vBalanceAcctInfo);

    /**
     * 退款下账成功，更新电子账簿余额资金
     * @param vBalanceAcctInfo
     * @param arrivalAmtFlag 资金到账标识
     */
    void updateBackRecvAmount(VBalanceAcctInfo vBalanceAcctInfo, String arrivalAmtFlag);

    /**
     * 退款下账成功，更新电子账簿余额资金（无手续费）
     * @param vBalanceAcctInfo
     * @param arrivalAmtFlag
     */
    void updateBackRecvAmountNoFee(VBalanceAcctInfo vBalanceAcctInfo, String arrivalAmtFlag);

    /**
     * 未分账或分账失败，退款下账成功，更新电子账簿余额资金
     * @param vBalanceAcctInfo
     */
    void updateBackRecvAmountNotAllocation(VBalanceAcctInfo vBalanceAcctInfo, String arrivalAmtFlag);

    /**
     * 退款下账，平台手续费电子账簿退回手续费
     * @param vBalanceAcctInfo
     */
    void updateBackAllocationAmount(VBalanceAcctInfo vBalanceAcctInfo);


    /**
     * 提现成功，更新商户电子账簿资金
     * @param vBalanceAcctInfo
     */
    void updateWithdrawalsAmount(VBalanceAcctInfo vBalanceAcctInfo);

}

