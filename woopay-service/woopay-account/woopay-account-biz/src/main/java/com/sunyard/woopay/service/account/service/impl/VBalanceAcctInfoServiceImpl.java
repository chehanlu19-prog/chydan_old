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
package com.sunyard.woopay.service.account.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.ArrivalFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.BalanceAcctEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.account.dto.issue.trade.BalanceQueryIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.BalanceQueryIssueRespDto;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;
import com.sunyard.woopay.service.account.mapper.VBalanceAcctInfoMapper;
import com.sunyard.woopay.service.account.service.VBalanceAcctInfoService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 电子账簿信息表
 *
 * @author daoq.c
 * @date 2021-04-09 16:08:24
 */
@Service
public class VBalanceAcctInfoServiceImpl extends ServiceImpl<VBalanceAcctInfoMapper, VBalanceAcctInfo> implements VBalanceAcctInfoService {

    @Override
    public void update(VBalanceAcctInfo vBalanceAcctInfo) {
        LocalDateTime currentTime = LocalDateTime.now();
        vBalanceAcctInfo.setUpdatedTime(currentTime);
        super.updateById(vBalanceAcctInfo);
    }

    @Override
    public void create(VBalanceAcctInfo vBalanceAcctInfo) {
        vBalanceAcctInfo.setSettledAmount(BigDecimal.ZERO);
        vBalanceAcctInfo.setPendingAmount(BigDecimal.ZERO);
        vBalanceAcctInfo.setExpensingAmount(BigDecimal.ZERO);
        vBalanceAcctInfo.setFeeAllocationAmount(BigDecimal.ZERO);
        // 状态：N-未冻结，C-已冻结
        vBalanceAcctInfo.setStatus(BalanceAcctEnum.FROZEN_NO.getCode());
        // 创建、修改时间
        LocalDateTime currentTime = LocalDateTime.now();
        vBalanceAcctInfo.setCreatedTime(currentTime);
        vBalanceAcctInfo.setUpdatedTime(currentTime);
        super.save(vBalanceAcctInfo);
    }

    @Override
    public List<BalanceQueryIssueRespDto> query(BalanceQueryIssueReqDto balanceQueryIssueReqDto) {
        String bizUserId = balanceQueryIssueReqDto.getBizUserId();
        String balanceId = balanceQueryIssueReqDto.getBalanceAcctId();
        return baseMapper.query(bizUserId, balanceId);
    }

    @Override
    public void updateAddAmount(VBalanceAcctInfo vBalanceAcctInfo) {
        vBalanceAcctInfo.setUpdatedTime(LocalDateTime.now());
        baseMapper.updateAddAmount(vBalanceAcctInfo);
    }

    @Override
    public void updateArrivalAmount(VBalanceAcctInfo vBalanceAcctInfo) {
        baseMapper.updateArrivalAmount(vBalanceAcctInfo);
    }

    @Override
    public void updateRecvAllocationAmount(VBalanceAcctInfo vBalanceAcctInfo) {
        baseMapper.updateRecvAllocationAmount(vBalanceAcctInfo);
    }

    @Override
    public void updatePayAllocationAmount(VBalanceAcctInfo vBalanceAcctInfo) {
        baseMapper.updatePayAllocationAmount(vBalanceAcctInfo);
    }

    @Override
    public void updateBackRecvAmount(VBalanceAcctInfo vBalanceAcctInfo, String arrivalAmtFlag) {
        if(StringUtils.equals(arrivalAmtFlag, ArrivalFlagEnum.YES.getCode())){
            // 资金到账，发起退款下账，扣除电子账簿中可用余额
            baseMapper.updateBackRecvArrivalAmount(vBalanceAcctInfo);
        } else if(StringUtils.equals(arrivalAmtFlag, ArrivalFlagEnum.NO.getCode())){
            // 资金未到账，发起退款下账，扣除电子账簿中在途不可用余额
            baseMapper.updateBackRecvNotArrivalAmount(vBalanceAcctInfo);
        }
    }

    @Override
    public void updateBackRecvAmountNoFee(VBalanceAcctInfo vBalanceAcctInfo, String arrivalAmtFlag) {
        if(StringUtils.equals(arrivalAmtFlag, ArrivalFlagEnum.YES.getCode())){
            // 资金到账，发起退款下账，扣除电子账簿中可用余额
            baseMapper.updateBackRecvArrivalAmount(vBalanceAcctInfo);
        } else if(StringUtils.equals(arrivalAmtFlag, ArrivalFlagEnum.NO.getCode())){
            // 资金未到账，发起退款下账，扣除电子账簿中在途不可用余额
            baseMapper.updateBackRecvNotArrivalAmount(vBalanceAcctInfo);
        }
    }

    @Override
    public void updateBackRecvAmountNotAllocation(VBalanceAcctInfo vBalanceAcctInfo, String arrivalAmtFlag) {
        if(StringUtils.equals(arrivalAmtFlag, ArrivalFlagEnum.YES.getCode())){
            // 未分账并且资金到账，扣除电子账簿可用余额、手续费余额
            baseMapper.updateBackRecvNotAmountAllocationByArrival(vBalanceAcctInfo);
        } else if(StringUtils.equals(arrivalAmtFlag, ArrivalFlagEnum.NO.getCode())){
            // 未分账并且资金未到账，扣除电子账簿在途不可用余额、手续费余额
            baseMapper.updateBackRecvNotAmountAllocationByNotArrival(vBalanceAcctInfo);
        }
    }

    @Override
    public void updateBackAllocationAmount(VBalanceAcctInfo vBalanceAcctInfo) {
        baseMapper.updateBackAllocationAmount(vBalanceAcctInfo);
    }

    @Override
    public void updateWithdrawalsAmount(VBalanceAcctInfo vBalanceAcctInfo) {
        baseMapper.updateWithdrawalsAmount(vBalanceAcctInfo);
    }
}
