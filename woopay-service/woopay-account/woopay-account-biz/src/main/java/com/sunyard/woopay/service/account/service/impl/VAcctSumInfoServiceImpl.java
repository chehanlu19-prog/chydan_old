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

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.account.entity.VAcctSumInfo;
import com.sunyard.woopay.service.account.mapper.VAcctSumInfoMapper;
import com.sunyard.woopay.service.account.service.VAcctSumInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 虚拟账务每日交易汇总表
 *
 * @author daoq.c
 * @date 2021-08-16 11:32:02
 */
@Slf4j
@Service
public class VAcctSumInfoServiceImpl extends ServiceImpl<VAcctSumInfoMapper, VAcctSumInfo> implements VAcctSumInfoService {

    @Override
    public void addPayAcctSumInfo(String acctDate, BigDecimal acctAmount) {
        /*VAcctSumInfo vAcctSumInfo = baseMapper.selectOne(
                Wrappers.lambdaQuery(VAcctSumInfo.class).eq(VAcctSumInfo::getAcctDate, acctDate));*/
        VAcctSumInfo vAcctSumInfo = baseMapper.selectById(acctDate);
        log.info("当日汇总记录数据：{}", JSONObject.toJSON(vAcctSumInfo));
        if(null == vAcctSumInfo){
            // 新增统计
            vAcctSumInfo = new VAcctSumInfo();
            vAcctSumInfo.setAcctDate(acctDate);
            vAcctSumInfo.setPayAmount(acctAmount);
            vAcctSumInfo.setPayCount("1");
            vAcctSumInfo.setCreatedTime(LocalDateTime.now());
            vAcctSumInfo.setUpdatedTime(LocalDateTime.now());
            baseMapper.insert(vAcctSumInfo);
        } else {
            // 更新
            BigDecimal payAmount = vAcctSumInfo.getPayAmount().add(acctAmount);
            vAcctSumInfo.setPayAmount(payAmount);
            int count = Integer.valueOf(vAcctSumInfo.getPayCount());
            count ++ ;
            vAcctSumInfo.setPayCount(String.valueOf(count));
            vAcctSumInfo.setUpdatedTime(LocalDateTime.now());
            baseMapper.updateById(vAcctSumInfo);
        }
    }
}
