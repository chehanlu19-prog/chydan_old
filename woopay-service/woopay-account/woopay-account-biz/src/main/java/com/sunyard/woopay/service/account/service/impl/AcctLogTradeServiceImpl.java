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
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.data.entity.AcctLogTrade;
import com.sunyard.woopay.data.mapper.AcctLogTradeMapper;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.service.account.dto.req.CountOutPendAmtReqDto;
import com.sunyard.woopay.service.account.dto.resp.CountOutPendAmtRespDto;
import com.sunyard.woopay.service.account.service.AcctLogTradeService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 账户流水表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@Service
public class AcctLogTradeServiceImpl extends ServiceImpl<AcctLogTradeMapper, AcctLogTrade> implements AcctLogTradeService {

    @Override
    public Boolean insert(AcctLogTrade acctLogTrade) {
        acctLogTrade.setAcctDate(DateUtils.getDate());
        LocalDateTime currentTime = LocalDateTime.now();
        acctLogTrade.setCreatedTime(currentTime);
        acctLogTrade.setUpdatedTime(currentTime);
        return super.save(acctLogTrade);
    }

    @Override
    public Boolean insertBatch(List<AcctLogTrade> acctLogTradeList) {
        return super.saveBatch(acctLogTradeList);
    }

    @Override
    public AcctLogTrade findByOrderId(String orderId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("order_id", orderId);
        return super.getOne(queryWrapper);
    }

    @Override
    public CollectionPo countOutPendAmt(String blngSrcId, String blngSrcTp, String galleryId, String acctDate) {
        return baseMapper.countOutPendAmt(blngSrcId, blngSrcTp, galleryId, acctDate);
    }

    @Override
    public AcctLogTrade findByCondition(String bookNo, String trxScenes, String orderId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("book_no", bookNo);
        queryWrapper.eq("order_id", orderId);
        queryWrapper.eq("trx_scenes", trxScenes);
        return super.getOne(queryWrapper);
    }
}
