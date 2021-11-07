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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.payment.entity.SysNotify;
import com.sunyard.woopay.service.payment.mapper.SysNotifyMapper;
import com.sunyard.woopay.service.payment.service.SysNotifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 
 *
 * @author pigx code generator
 * @date 2021-04-27 15:47:38
 */
@Service
public class SysNotifyServiceImpl extends ServiceImpl<SysNotifyMapper, SysNotify> implements SysNotifyService {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Override
    public Page<SysNotify> pageList(Page page, SysNotify sysNotify) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq(sysNotify.getBizSysId()!=null,"biz_sys_id",sysNotify.getBizSysId());
        return super.page(page,queryWrapper);
    }

    @Override
    public Boolean saveInfo(SysNotify entity) {
        // 生成主键
        String id = sequence.nextNo();
        entity.setId(id);
        LocalDateTime currentTime = LocalDateTime.now();
        entity.setUpdatedTime(currentTime);
        entity.setCreatedTime(currentTime);
        return super.save(entity);
    }

    @Override
    public Boolean updateInfo(SysNotify entity) {
        LocalDateTime currentTime = LocalDateTime.now();
        entity.setUpdatedTime(currentTime);
        return super.updateById(entity);
    }

    @Override
    public Boolean findOne(String bizSysId,String notifyType) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq(bizSysId!=null,"biz_sys_id",bizSysId).eq(notifyType!=null,"notify_type",notifyType);
        return SqlHelper.retBool(count(queryWrapper));
    }


}
