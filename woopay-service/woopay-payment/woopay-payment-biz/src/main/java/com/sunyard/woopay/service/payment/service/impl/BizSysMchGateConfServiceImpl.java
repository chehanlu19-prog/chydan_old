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
package com.sunyard.woopay.service.payment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.payment.entity.BizSysMchGateConf;
import com.sunyard.woopay.service.payment.mapper.BizSysMchGateConfMapper;
import com.sunyard.woopay.service.payment.service.BizSysMchGateConfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 网关业务配置管理表
 *
 * @author pigx code generator
 * @date 2021-01-14 16:33:43
 */
@Service
public class BizSysMchGateConfServiceImpl extends ServiceImpl<BizSysMchGateConfMapper, BizSysMchGateConf> implements BizSysMchGateConfService {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Override
    public boolean save(BizSysMchGateConf entity) {
        entity.setId(sequence.nextNo());
        entity.setStatus(ParamResolver.getStr("ROUTE_STATUS"));
//        entity.setBizType("1");
        // 创建时间
        LocalDateTime currentTime = LocalDateTime.now();
        entity.setCrtTime(currentTime);
        entity.setUpdTime(currentTime);
        return super.save(entity);
    }

    @Override
    public boolean updateById(BizSysMchGateConf entity) {
        LocalDateTime currentTime = LocalDateTime.now();
        entity.setUpdTime(currentTime);
        return super.updateById(entity);
    }

    @Override
    public Boolean checkMchGateConf(BizSysMchGateConf bizSysMchGateConf) {
        QueryWrapper queryWrapper=new QueryWrapper();
        queryWrapper.eq(bizSysMchGateConf.getBizSysId()!=null,"biz_sys_id",bizSysMchGateConf.getBizSysId())
                .eq(bizSysMchGateConf.getGateBankId()!=null,"gate_bank_id",bizSysMchGateConf.getGateBankId())
                .eq(bizSysMchGateConf.getRouteId()!=null,"route_id",bizSysMchGateConf.getRouteId())
                .eq(bizSysMchGateConf.getAppType()!=null,"app_type",bizSysMchGateConf.getAppType())
                .eq(bizSysMchGateConf.getAccountRouteId()!=null,"account_route_id",bizSysMchGateConf.getAccountRouteId())
                .ne(bizSysMchGateConf.getId()!=null,"id",bizSysMchGateConf.getId());
        Integer count=baseMapper.selectCount(queryWrapper);
        return SqlHelper.retBool(count);
    }
}
