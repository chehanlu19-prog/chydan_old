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
import com.sunyard.woopay.service.account.entity.VAccountRouteUsrDefault;
import com.sunyard.woopay.service.account.mapper.VAccountRouteUsrDefaultMapper;
import com.sunyard.woopay.service.account.service.VAccountRouteUsrDefaultService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户默认账户路由表
 *
 * @author daoq.c
 * @date 2021-03-21 15:21:46
 */
@Service
public class VAccountRouteUsrDefaultServiceImpl extends ServiceImpl<VAccountRouteUsrDefaultMapper, VAccountRouteUsrDefault> implements VAccountRouteUsrDefaultService {

    @Override
    public void create(VAccountRouteUsrDefault vAccountRouteUsrDefault) {
        // 创建、修改时间
        LocalDateTime currentTime = LocalDateTime.now();
        vAccountRouteUsrDefault.setCrtTime(currentTime);
        vAccountRouteUsrDefault.setUpdTime(currentTime);
        super.save(vAccountRouteUsrDefault);
    }

    @Override
    public void update(VAccountRouteUsrDefault vAccountRouteUsrDefault) {
        // 修改时间
        LocalDateTime currentTime = LocalDateTime.now();
        vAccountRouteUsrDefault.setUpdTime(currentTime);
        super.updateById(vAccountRouteUsrDefault);
    }
}
