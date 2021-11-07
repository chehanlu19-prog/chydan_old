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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.payment.entity.BizSysRouteInfo;
import com.sunyard.woopay.service.payment.mapper.BizSysRouteInfoMapper;
import com.sunyard.woopay.service.payment.service.BizSysRouteInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 业务系统路由信息表
 *
 * @author pigx code generator
 * @date 2020-12-18 15:46:58
 */
@Service
public class BizSysRouteInfoServiceImpl extends ServiceImpl<BizSysRouteInfoMapper, BizSysRouteInfo> implements BizSysRouteInfoService {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Override
    public boolean save(BizSysRouteInfo entity) {
        // 生成主键
        String id = sequence.nextNo();
        entity.setId(id);
        entity.setRouteId(id);
        entity.setStatus(ParamResolver.getStr("ROUTE_STATUS"));
        // 创建时间
        LocalDateTime currentTime = LocalDateTime.now();
        entity.setCrtTime(currentTime);
        entity.setUpdTime(currentTime);
        return super.save(entity);
    }

    @Override
    public boolean updateById(BizSysRouteInfo entity) {
        // 修改时间
        LocalDateTime currentTime = LocalDateTime.now();
        entity.setUpdTime(currentTime);
        return super.updateById(entity);
    }

	@Override
	public Boolean removeById(String id) {
		return baseMapper.removeById(id);
	}

    @Override
    public Page<BizSysRouteInfo> listAll(Page page, BizSysRouteInfo info) {
        return baseMapper.listAll(page,info);
    }
}
