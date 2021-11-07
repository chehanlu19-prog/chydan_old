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
import com.sunyard.woopay.service.payment.account.entity.VAccountRouteInfo;
import com.sunyard.woopay.service.payment.account.mapper.VAccountRouteInfoMapper;
import com.sunyard.woopay.service.payment.account.service.VAccountRouteInfoService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 账户路由信息表
 *
 * @author pigx code generator
 * @date 2021-03-24 10:24:11
 */
@Service
public class VAccountRouteInfoServiceImpl extends ServiceImpl<VAccountRouteInfoMapper, VAccountRouteInfo> implements VAccountRouteInfoService {

    @Override
    public Page<VAccountRouteInfo> pageListAll(Page page, VAccountRouteInfo vAccountRouteInfo) {
        return baseMapper.pageListAll(page,vAccountRouteInfo,"woopayx_account");
    }

    @Override
    public List<VAccountRouteInfo> getAccountRouteName(String bizSysId) {
        return baseMapper.getAccountRouteName(bizSysId,"woopayx_account");
    }

    @Override
    public VAccountRouteInfo getByAccountRouteId(String accountRouteId) {
        return baseMapper.getByAccountRouteId(accountRouteId,"woopayx_account");
    }

    @Override
    public Boolean saveInfo(VAccountRouteInfo vAccountRouteInfo) {
        vAccountRouteInfo.setCrtTime(LocalDateTime.now());
        vAccountRouteInfo.setUpdTime(LocalDateTime.now());
        vAccountRouteInfo.setStatus(ParamResolver.getStr("ROUTE_STATUS"));
        return SqlHelper.retBool(baseMapper.saveInfo(vAccountRouteInfo,"woopayx_account"));
    }

    @Override
    public Boolean updateInfo(VAccountRouteInfo vAccountRouteInfo) {
        vAccountRouteInfo.setUpdTime(LocalDateTime.now());
        return SqlHelper.retBool(baseMapper.updateInfo(vAccountRouteInfo,"woopayx_account"));
    }

    @Override
    public Boolean deleteByAccRouteId(String accRouteId) {
        return SqlHelper.retBool(baseMapper.deleteByAccRouteId(accRouteId,"woopayx_account"));
    }

    @Override
    public Boolean getCount(VAccountRouteInfo vAccountRouteInfo) {
        return SqlHelper.retBool(baseMapper.getCount(vAccountRouteInfo,"woopayx_account"));
    }
}
