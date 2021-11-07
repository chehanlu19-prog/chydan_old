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
package com.sunyard.woopay.service.payment.account.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.payment.account.entity.VAccountSystemInfo;
import com.sunyard.woopay.service.payment.account.mapper.VAccountSystemInfoMapper;
import com.sunyard.woopay.service.payment.account.service.VAccountSystemInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 外部账户系统表
 *
 * @author pigx code generator
 * @date 2021-03-24 10:24:22
 */
@Service
public class VAccountSystemInfoServiceImpl extends ServiceImpl<VAccountSystemInfoMapper, VAccountSystemInfo> implements VAccountSystemInfoService {
    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Override
    public Page<VAccountSystemInfo> pageListAll(Page page, VAccountSystemInfo vAccountSystemInfo) {
        return baseMapper.pageListAll(page,vAccountSystemInfo,"woopayx_account");
    }

    @Override
    public List<VAccountSystemInfo> getAccountSystemName(String accountSysId) {
        return baseMapper.getAccountSystemName(accountSysId,"woopayx_account");
    }

    @Override
    public Boolean saveInfo(VAccountSystemInfo vAccountSystemInfo) {
        vAccountSystemInfo.setAccountSysId(sequence.nextNo());
        vAccountSystemInfo.setCrtTime(LocalDateTime.now());
        vAccountSystemInfo.setStatus(ParamResolver.getStr("ROUTE_STATUS"));
        vAccountSystemInfo.setUpdTime(LocalDateTime.now());
        return SqlHelper.retBool(baseMapper.saveInfo(vAccountSystemInfo,"woopayx_account"));
    }

    @Override
    public Boolean updateInfo(VAccountSystemInfo vAccountSystemInfo) {
        vAccountSystemInfo.setUpdTime(LocalDateTime.now());
        return SqlHelper.retBool(baseMapper.updateInfo(vAccountSystemInfo,"woopayx_account"));
    }

    @Override
    public Boolean removeByAccSysId(String accountSysId) {
        return SqlHelper.retBool(baseMapper.removeByAccSysId(accountSysId,"woopayx_account"));
    }

    @Override
    public Boolean getCount(VAccountSystemInfo vAccountSystemInfo) {
        return SqlHelper.retBool(baseMapper.getCount(vAccountSystemInfo,"woopayx_account"));
    }
}
