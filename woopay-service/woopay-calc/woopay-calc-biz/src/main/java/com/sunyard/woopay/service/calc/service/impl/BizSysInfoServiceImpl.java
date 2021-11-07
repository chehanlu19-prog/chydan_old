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
package com.sunyard.woopay.service.calc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.calc.dto.BizSysInfoDto;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import com.sunyard.woopay.service.calc.entity.BizSysSecretKeyConf;
import com.sunyard.woopay.service.calc.mapper.BizSysInfoMapper;
import com.sunyard.woopay.service.calc.service.BizSysInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 业务系统信息表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:36
 */
@Service
public class BizSysInfoServiceImpl extends ServiceImpl<BizSysInfoMapper, BizSysInfo> implements BizSysInfoService {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private BizSysSecretKeyConfServiceImpl bizSysSecretKeyConfService;

    @Override
    public BizSysInfo findOne(String bizSysId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("biz_sys_id", bizSysId);
        return getOne(queryWrapper);
    }

    @Override
    public BizSysSecretKeyConf findSecretKey(String bizSysId, String signType) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("biz_sys_id", bizSysId);
        queryWrapper.eq("sign_type", signType);
        return bizSysSecretKeyConfService.getOne(queryWrapper);
    }

    @Override
    public List<BizSysInfo> findBizSysByEvent(String bizSysId, String eventType) {
        return baseMapper.findBizSys(bizSysId, eventType);
    }

    @Override
    public List<BizSysInfoDto> findBizSysAndChannel(String bizSysId) {
        return baseMapper.findBizSysAndChannel(bizSysId);
    }
}
