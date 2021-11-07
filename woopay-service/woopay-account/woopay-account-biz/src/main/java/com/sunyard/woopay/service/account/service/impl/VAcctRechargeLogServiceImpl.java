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
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AllocationFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.ArrivalFlagEnum;
import com.sunyard.woopay.service.account.entity.VAcctRechargeLog;
import com.sunyard.woopay.service.account.mapper.VAcctRechargeLogMapper;
import com.sunyard.woopay.service.account.service.VAcctRechargeLogService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 虚拟账务充值流水表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:05
 */
@Service
public class VAcctRechargeLogServiceImpl extends ServiceImpl<VAcctRechargeLogMapper, VAcctRechargeLog> implements VAcctRechargeLogService {

    @Override
    public void saveRechargeLog(VAcctRechargeLog vAcctRechargeLog) {
        // 创建、修改时间
        LocalDateTime currentTime = LocalDateTime.now();
        vAcctRechargeLog.setCreatedTime(currentTime);
        vAcctRechargeLog.setUpdatedTime(currentTime);
        vAcctRechargeLog.setStatus(AcctStatusEnum.INIT.getCode());
        vAcctRechargeLog.setAllocationFlag(AllocationFlagEnum.NO.getCode());
        vAcctRechargeLog.setArrivalFlag(ArrivalFlagEnum.NO.getCode());
        vAcctRechargeLog.setRefundCnt(0);
        vAcctRechargeLog.setRefundAmount(BigDecimal.ZERO);
        this.baseMapper.insert(vAcctRechargeLog);
    }

    @Override
    public void updateRechargeLog(VAcctRechargeLog vAcctRechargeLog) {
        LocalDateTime currentTime = LocalDateTime.now();
        vAcctRechargeLog.setUpdatedTime(currentTime);
        this.baseMapper.updateById(vAcctRechargeLog);
    }

    @Override
    public List<VAcctRechargeLog> findAll(String arrivalFlag) {
        return baseMapper.findAll(arrivalFlag);
    }

    @Override
    public List<VAcctRechargeLog> findNotAllocationAll(String arrivalFlag) {
        return baseMapper.findNotAllocationAll(arrivalFlag);
    }

    @Override
    public List<VAcctRechargeLog> findNotArrival(String arrivalDate) {
        return baseMapper.findNotArrival(arrivalDate);
    }

    @Override
    public void updateRefundResult(VAcctRechargeLog vAcctRechargeLog) {
        baseMapper.updateRefundResult(vAcctRechargeLog);
    }
}
