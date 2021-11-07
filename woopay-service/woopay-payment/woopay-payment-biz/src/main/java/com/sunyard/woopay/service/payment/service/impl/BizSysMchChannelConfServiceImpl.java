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
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.payment.entity.BizSysMchChannelConf;
import com.sunyard.woopay.service.payment.mapper.BizSysMchChannelConfMapper;
import com.sunyard.woopay.service.payment.service.BizSysMchChannelConfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 支付渠道配置表
 *
 * @author pigx code generator
 * @date 2021-01-11 16:13:55
 */
@Service
public class BizSysMchChannelConfServiceImpl extends ServiceImpl<BizSysMchChannelConfMapper, BizSysMchChannelConf> implements BizSysMchChannelConfService {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Override
    public boolean save(BizSysMchChannelConf entity) {
        entity.setId(sequence.nextNo());
        entity.setStatus(ParamResolver.getStr("ROUTE_STATUS"));
        // 创建时间
        LocalDateTime currentTime = LocalDateTime.now();
        entity.setCrtTime(currentTime);
        entity.setUpdTime(currentTime);
        return super.save(entity);
    }

    @Override
    public boolean updateById(BizSysMchChannelConf entity) {
        LocalDateTime currentTime = LocalDateTime.now();
        entity.setUpdTime(currentTime);
        return super.updateById(entity);
    }


    @Override
    public Page<BizSysMchChannelConf> listAll(Page page, BizSysMchChannelConf info) {
        return baseMapper.listAll(page,info);
    }

	@Override
	public BizSysMchChannelConf searchBizMchChannellConf(String bizSysId, String gateChnId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("gate_chn_id",gateChnId);
		return baseMapper.selectOne(queryWrapper);
	}

    @Override
    public Boolean checkName(BizSysMchChannelConf bizSysMchChannelConf) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq(bizSysMchChannelConf.getGateChnName()!=null,"gate_chn_name",bizSysMchChannelConf.getGateChnName())
                .ne(bizSysMchChannelConf.getId()!=null,"id",bizSysMchChannelConf.getId());
        return SqlHelper.retBool(baseMapper.selectCount(queryWrapper));
    }
}
