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
import com.sunyard.woopay.service.order.mapper.FeeBizUserConfMapper;
import com.sunyard.woopay.service.order.po.FeeBizUserConf;
import com.sunyard.woopay.service.order.service.FeeBizUserConfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 业务系统信息表
 *
 * @author wd
 * @date 2021-04-16 10:40:36
 */
@Service
public class FeeBizUserConfServiceImpl extends ServiceImpl<FeeBizUserConfMapper, FeeBizUserConf> implements FeeBizUserConfService {
	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public FeeBizUserConf selectFeeConfByUserId(String merchantId, String bizSysId, String type,String feeType) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_usr_id",merchantId);
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("type",type);
		queryWrapper.eq("fee_type",feeType);
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public Boolean saveInfo(FeeBizUserConf feeBizUserConf) {
		String id = sequence.nextNo();
		feeBizUserConf.setId(id);
//        entity.setRouteId(id);
		// 创建时间
		LocalDateTime currentTime = LocalDateTime.now();
		feeBizUserConf.setCrtTime(currentTime);
		feeBizUserConf.setUpdTime(currentTime);
		return SqlHelper.retBool(baseMapper.insert(feeBizUserConf));
	}

	@Override
	public Boolean updateInfo(FeeBizUserConf feeBizUserConf) {
		feeBizUserConf.setUpdTime(LocalDateTime.now());
		return SqlHelper.retBool(baseMapper.updateById(feeBizUserConf));
	}

	@Override
	public Boolean findFeeConf(String bizSysId, String feeType, String bizUsrId,String type) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_usr_id",bizUsrId);
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("fee_type",feeType);
		queryWrapper.eq("type",type);
		return SqlHelper.retBool(baseMapper.selectCount(queryWrapper));
	}
}
