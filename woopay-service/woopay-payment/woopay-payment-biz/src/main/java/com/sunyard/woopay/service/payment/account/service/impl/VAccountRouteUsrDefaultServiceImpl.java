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
import com.sunyard.woopay.service.payment.account.entity.VAccountRouteUsrDefault;
import com.sunyard.woopay.service.payment.account.mapper.VAccountRouteUsrDefaultMapper;
import com.sunyard.woopay.service.payment.account.service.VAccountRouteUsrDefaultService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户默认账户路由表
 *
 * @author pigx code generator
 * @date 2021-03-24 10:24:18
 */
@Service
public class VAccountRouteUsrDefaultServiceImpl extends ServiceImpl<VAccountRouteUsrDefaultMapper, VAccountRouteUsrDefault> implements VAccountRouteUsrDefaultService {

    @Override
    public Page<VAccountRouteUsrDefault> pageList(Page page, VAccountRouteUsrDefault vAccountRouteUsrDefault) {
        return baseMapper.pageList(page,vAccountRouteUsrDefault,"woopayx_account");
    }

    @Override
    public Boolean updateInfo(VAccountRouteUsrDefault vAccountRouteUsrDefault) {
        vAccountRouteUsrDefault.setUpdTime(LocalDateTime.now());
        return SqlHelper.retBool(baseMapper.updateInfo(vAccountRouteUsrDefault,"woopayx_account"));
    }

    @Override
    public Boolean removeDefault(String bizUsrId) {
        return SqlHelper.retBool(baseMapper.removeDefault(bizUsrId,"woopayx_account"));
    }

    @Override
    public Boolean saveInfo(VAccountRouteUsrDefault vAccountRouteUsrDefault) {
        vAccountRouteUsrDefault.setCrtTime(LocalDateTime.now());
        vAccountRouteUsrDefault.setUpdTime(LocalDateTime.now());
        return SqlHelper.retBool(baseMapper.saveInfo(vAccountRouteUsrDefault,"woopayx_account"));
    }

    @Override
    public Boolean getCount(VAccountRouteUsrDefault vAccountRouteUsrDefault) {
        return SqlHelper.retBool(baseMapper.getCount(vAccountRouteUsrDefault,"woopayx_account"));
    }
}
