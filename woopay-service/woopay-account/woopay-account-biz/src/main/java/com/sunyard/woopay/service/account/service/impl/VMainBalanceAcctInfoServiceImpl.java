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
import com.sunyard.woopay.common.core.constant.enums.BalanceAcctEnum;
import com.sunyard.woopay.service.account.entity.VMainBalanceAcctInfo;
import com.sunyard.woopay.service.account.mapper.VMainBalanceAcctInfoMapper;
import com.sunyard.woopay.service.account.service.VMainBalanceAcctInfoService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 电子账簿信息表
 *
 * @author daoq.c
 * @date 2021-04-09 16:08:25
 */
@Service
public class VMainBalanceAcctInfoServiceImpl extends ServiceImpl<VMainBalanceAcctInfoMapper, VMainBalanceAcctInfo> implements VMainBalanceAcctInfoService {

    @Override
    public void create(VMainBalanceAcctInfo vMainBalanceAcctInfo) {
        vMainBalanceAcctInfo.setSettledAmount(BigDecimal.ZERO);
        vMainBalanceAcctInfo.setPendingAmount(BigDecimal.ZERO);
        vMainBalanceAcctInfo.setExpensingAmount(BigDecimal.ZERO);
        // 状态：N-未冻结，C-已冻结
        vMainBalanceAcctInfo.setStatus(BalanceAcctEnum.FROZEN_NO.getCode());
        // 创建、修改时间
        LocalDateTime currentTime = LocalDateTime.now();
        vMainBalanceAcctInfo.setCreatedTime(currentTime);
        vMainBalanceAcctInfo.setUpdatedTime(currentTime);
        super.save(vMainBalanceAcctInfo);
    }
}
