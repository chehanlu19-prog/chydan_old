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
import com.sunyard.woopay.service.payment.account.entity.VAccountRouteSysDefault;
import com.sunyard.woopay.service.payment.account.mapper.VAccountRouteSysDefaultMapper;
import com.sunyard.woopay.service.payment.account.service.VAccountRouteSysDefaultService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 业务系统默认账户路由表
 *
 * @author pigx code generator
 * @date 2021-04-15 20:53:10
 */
@Service
public class VAccountRouteSysDefaultServiceImpl extends ServiceImpl<VAccountRouteSysDefaultMapper, VAccountRouteSysDefault> implements VAccountRouteSysDefaultService {

    @Override
    public Page<VAccountRouteSysDefault> pageList(Page page, VAccountRouteSysDefault vAccountRouteSysDefault) {
        return baseMapper.pageList(page,vAccountRouteSysDefault,"woopayx_account");
    }

    @Override
    public Boolean updateInfo(VAccountRouteSysDefault vAccountRouteSysDefault) {
        vAccountRouteSysDefault.setUpdTime(LocalDateTime.now());
        return SqlHelper.retBool(baseMapper.updateInfo(vAccountRouteSysDefault,"woopayx_account"));
    }

    @Override
    public Boolean removeDefault(String bizSysId) {
        return SqlHelper.retBool(baseMapper.removeDefault(bizSysId,"woopayx_account"));
    }

    @Override
    public Boolean saveInfo(VAccountRouteSysDefault vAccountRouteSysDefault) {
        vAccountRouteSysDefault.setUpdTime(LocalDateTime.now());
        vAccountRouteSysDefault.setCrtTime(LocalDateTime.now());
        return SqlHelper.retBool(baseMapper.saveInfo(vAccountRouteSysDefault,"woopayx_account"));
    }

    @Override
    public Boolean getCount(VAccountRouteSysDefault vAccountRouteSysDefault) {
        return SqlHelper.retBool(baseMapper.getCount(vAccountRouteSysDefault,"woopayx_account"));
    }
}
