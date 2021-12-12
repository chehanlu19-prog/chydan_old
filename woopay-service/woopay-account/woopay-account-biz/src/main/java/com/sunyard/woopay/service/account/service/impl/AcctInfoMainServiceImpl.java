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
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.mapper.AcctInfoMainMapper;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户信息表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@Service
public class AcctInfoMainServiceImpl extends ServiceImpl<AcctInfoMainMapper, AcctInfoMain> implements AcctInfoMainService {

    @Override
    public Boolean insert(AcctInfoMain acctInfoMain) {
        acctInfoMain.setFreezeAmt(BigDecimal.ZERO);
        acctInfoMain.setTotalAmt(BigDecimal.ZERO);
        acctInfoMain.setUsableAmt(BigDecimal.ZERO);
        acctInfoMain.setOverQuota(BigDecimal.ZERO);
        acctInfoMain.setPendAmt(BigDecimal.ZERO);
        acctInfoMain.setStatus("I");
        acctInfoMain.setCurrency("CNY");
        LocalDateTime currentTime = LocalDateTime.now();
        acctInfoMain.setCreatedTime(currentTime);
        acctInfoMain.setUpdatedTime(currentTime);
        return super.save(acctInfoMain);
    }
}