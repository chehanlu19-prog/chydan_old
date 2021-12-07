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
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogTrade;
import com.sunyard.woopay.data.mapper.AcctInfoElecBookMapper;
import com.sunyard.woopay.data.mapper.AcctInfoMainMapper;
import com.sunyard.woopay.data.mapper.AcctLogTradeMapper;
import com.sunyard.woopay.service.account.service.AcctLogTradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 账户流水表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@Service
public class AcctLogTradeServiceImpl extends ServiceImpl<AcctLogTradeMapper, AcctLogTrade> implements AcctLogTradeService {

    @Autowired
    private AcctInfoElecBookMapper acctInfoElecBookMapper;

    @Autowired
    private AcctInfoMainMapper acctInfoMainMapper;

    /**
     * 记账交易
     * @param acctLogTrade
     * @param acctInfoElecBook
     * @param acctInfoMain
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean incomeAcctTrade(AcctLogTrade acctLogTrade, AcctInfoElecBook acctInfoElecBook, AcctInfoMain acctInfoMain) {
        LocalDateTime currentTime = LocalDateTime.now();
        acctInfoElecBook.setUpdatedTime(currentTime);



        acctLogTrade.setCreatedTime(currentTime);
        acctLogTrade.setUpdatedTime(currentTime);


        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean outAcctTrade(AcctLogTrade acctLogTrade, AcctInfoElecBook acctInfoElecBook, AcctInfoMain acctInfoMain) {
        LocalDateTime currentTime = LocalDateTime.now();
        acctLogTrade.setCreatedTime(currentTime);
        acctLogTrade.setUpdatedTime(currentTime);
        return null;
    }
}
