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

package com.sunyard.woopay.service.account.mapper;

import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.service.account.dto.issue.trade.BalanceQueryIssueRespDto;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 电子账簿信息表
 *
 * @author daoq.c
 * @date 2021-04-09 16:08:24
 */
@Mapper
public interface VBalanceAcctInfoMapper extends WoopayBaseMapper<VBalanceAcctInfo> {

    /**
     * 查询用户电子账簿
     * @param bizUserId
     * @param balanceId
     * @return
     */
    List<BalanceQueryIssueRespDto> query(@Param("bizUserId") String bizUserId, @Param("balanceId") String balanceId);

    /**
     * 更新电子账簿-在途不可用余额、待分账手续费资金
     * @param vBalanceAcctInfo
     */
    void updateAddAmount(VBalanceAcctInfo vBalanceAcctInfo);

    /**
     * 更新资金到账，在途不可用余额转到可用余额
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
     * 资金到账，发起退款下账，扣除电子账簿中可用余额
     * @param vBalanceAcctInfo
     */
    void updateBackRecvArrivalAmount(VBalanceAcctInfo vBalanceAcctInfo);

    /**
     * 资金未到账，发起退款下账，扣除电子账簿中在途不可用余额
     * @param vBalanceAcctInfo
     */
    void updateBackRecvNotArrivalAmount(VBalanceAcctInfo vBalanceAcctInfo);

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

//    /**
//     * 手续费分账失败的记账进行退款下账后，更新电子账簿
//     * @param vBalanceAcctInfo
//     */
//    void updateBackRecvAmountByAllocationFaild(VBalanceAcctInfo vBalanceAcctInfo);

    /**
     * 未分账并且资金到账，扣除电子账簿可用余额、手续费余额
     * @param vBalanceAcctInfo
     */
    void updateBackRecvNotAmountAllocationByArrival(VBalanceAcctInfo vBalanceAcctInfo);

    /**
     * 未分账并且资金未到账，扣除电子账簿在途不可用余额、手续费余额
     * @param vBalanceAcctInfo
     */
    void updateBackRecvNotAmountAllocationByNotArrival(VBalanceAcctInfo vBalanceAcctInfo);


}
