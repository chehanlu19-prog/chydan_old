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
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.payment.entity.BizSysInfo;
import com.sunyard.woopay.service.payment.mapper.BizSysInfoMapper;
import com.sunyard.woopay.service.payment.service.BizSysInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 业务系统信息表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:36
 */
@Service
public class BizSysInfoServiceImpl extends ServiceImpl<BizSysInfoMapper, BizSysInfo> implements BizSysInfoService {

    @Autowired
    private BizSysSecretKeyConfServiceImpl bizSysSecretKeyConfService;

    @Override
    public <E extends IPage<BizSysInfo>> E page(E page, BizSysInfo bizSysInfo) {
        return page(page, Wrappers.query(bizSysInfo).ne("status", "D"));
    }

    @Override
    public BizSysInfo getDetailBySysId(String sysId) {
        return baseMapper.getDetailBySysId(sysId);
    }

    @Override
    public BizSysInfo getOne(String bizSysId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("biz_sys_id", bizSysId);
        return getOne(queryWrapper);
    }

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Override
    public boolean save(BizSysInfo entity) {
        // 生成主键
        String id = sequence.nextNo();
        entity.setId(id);
        entity.setStatus(ParamResolver.getStr("BIZ_SYS_STATUS"));
        entity.setCrtTime(LocalDateTime.now());
        entity.setUpdTime(LocalDateTime.now());
        entity.setParentId("root");
        return super.save(entity);
    }

    @Override
    public boolean updateById(BizSysInfo entity) {
        // 修改时间
        entity.setUpdTime(LocalDateTime.now());
        return super.updateById(entity);
    }


    @Override
    public boolean removeById(String id) {
        return baseMapper.removeById(id);
    }

    @Override
    public boolean updateStatus(String bizSysId, String status) {
        UpdateWrapper<BizSysInfo> wrapper = new UpdateWrapper<>();
        wrapper.eq("biz_sys_id", bizSysId);
        wrapper.set("status", status);
        return update(wrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveAndInitSecret(BizSysInfo entity) {
        boolean saveResult = this.save(entity);
        if (!saveResult) {
            return saveResult;
        }
        boolean initResult = this.initSecret(entity);
        if (!initResult) {
            throw new RuntimeException("秘钥初始化失败");
        }
        return initResult;
    }

    private boolean initSecret(BizSysInfo entity) {
        return bizSysSecretKeyConfService.initSecret(entity.getBizSysId(), "B");
    }
}
