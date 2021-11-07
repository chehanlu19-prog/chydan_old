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
package com.sunyard.woopay.service.order.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.order.mapper.FeeBizSysConfMapper;
import com.sunyard.woopay.service.order.po.FeeBizSysConf;
import com.sunyard.woopay.service.order.service.FeeBizSysConfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 业务系统信息表
 *
 * @author wd
 * @date 2021-04-16 10:40:38
 */
@Service
public class FeeBizSysConfServiceImpl extends ServiceImpl<FeeBizSysConfMapper, FeeBizSysConf> implements FeeBizSysConfService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public FeeBizSysConf selectFeeConfByBizSysId(String bizSysId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public Boolean saveInfo(FeeBizSysConf feeBizSysConf) {
		String id = sequence.nextNo();
		feeBizSysConf.setId(id);
//        entity.setRouteId(id);
		// 创建时间
		LocalDateTime currentTime = LocalDateTime.now();
		feeBizSysConf.setCrtTime(currentTime);
		feeBizSysConf.setUpdTime(currentTime);
		return SqlHelper.retBool(baseMapper.insert(feeBizSysConf));
	}

	@Override
	public Boolean updateInfo(FeeBizSysConf feeBizSysConf) {
		feeBizSysConf.setUpdTime(LocalDateTime.now());
		return SqlHelper.retBool(baseMapper.updateById(feeBizSysConf));
	}

	@Override
	public FeeBizSysConf findFeeConf(String bizSysId, String type,String feeType) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id", bizSysId);
		queryWrapper.eq("type", type);
		queryWrapper.eq("fee_type", feeType);
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public Boolean checkFeeConf(String bizSysId, String feeType, String type) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id", bizSysId);
		queryWrapper.eq("type", type);
		queryWrapper.eq("fee_type", feeType);
		return SqlHelper.retBool(baseMapper.selectCount(queryWrapper));
	}
}
