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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.mapper.AcctInfoElecBookMapper;
import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 电子账簿信息表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@Service
public class AcctInfoElecBookServiceImpl extends ServiceImpl<AcctInfoElecBookMapper, AcctInfoElecBook> implements AcctInfoElecBookService {

    @Override
    public List<AcctInfoElecBook> findAll(String acctNo, String bookType) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("acct_no", acctNo);
        if(StringUtils.isNotEmpty(bookType)){
            queryWrapper.eq("book_type", bookType);
        }
        return super.list(queryWrapper);
    }

    @Override
    public Boolean insert(AcctInfoElecBook acctInfoElecBook) {
        acctInfoElecBook.setTotalAmt(BigDecimal.ZERO);
        acctInfoElecBook.setFreezeAmt(BigDecimal.ZERO);
        acctInfoElecBook.setUsableAmt(BigDecimal.ZERO);
        acctInfoElecBook.setStatus("00");
        LocalDateTime currentTime = LocalDateTime.now();
        acctInfoElecBook.setCreatedTime(currentTime);
        acctInfoElecBook.setUpdatedTime(currentTime);
        return super.save(acctInfoElecBook);
    }

    @Override
    public void updatePendAmtIn(List<AcctInfoElecBook> acctInfoElecBookList) {
        baseMapper.updatePendAmtIn(acctInfoElecBookList);
    }

    @Override
    public void updatePendAmtOut(List<AcctInfoElecBook> acctInfoElecBookList) {
        baseMapper.updatePendAmtOut(acctInfoElecBookList);
    }

    @Override
    public void updateUsableAmtIn(List<AcctInfoElecBook> acctInfoElecBookList) {
        baseMapper.updateUsableAmtIn(acctInfoElecBookList);
    }

    @Override
    public void updateUsableAmtOut(List<AcctInfoElecBook> acctInfoElecBookList) {
        baseMapper.updateUsableAmtOut(acctInfoElecBookList);
    }
}
