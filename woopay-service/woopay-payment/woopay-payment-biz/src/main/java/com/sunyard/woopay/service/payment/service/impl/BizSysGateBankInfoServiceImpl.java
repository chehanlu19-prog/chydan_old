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
import com.sunyard.woopay.service.payment.entity.BizSysGateBankInfo;
import com.sunyard.woopay.service.payment.mapper.BizSysGateBankInfoMapper;
import com.sunyard.woopay.service.payment.service.BizSysGateBankInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 业务系统网关银行表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:36
 */
@Service
public class BizSysGateBankInfoServiceImpl extends ServiceImpl<BizSysGateBankInfoMapper, BizSysGateBankInfo> implements BizSysGateBankInfoService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public BizSysGateBankInfo getOne(String bizSysId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("gate_bank_id", bizSysId);
		return getOne(queryWrapper);
	}

	@Override
	public Boolean removeById(String id) {
		return baseMapper.removeById(id);
	}

	@Override
	public Page<BizSysGateBankInfo> listAll(Page page, BizSysGateBankInfo info) {
		return baseMapper.listAll(page, info);
	}

	@Override
	public Boolean getOneByName(BizSysGateBankInfo bizSysGateBankInfo) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.ne(bizSysGateBankInfo.getId() != null, "id", bizSysGateBankInfo.getId())
				.eq("gate_bank_name", bizSysGateBankInfo.getGateBankName());
		Integer count = baseMapper.selectCount(queryWrapper);
		return SqlHelper.retBool(count);
	}

	@Override
	public List<BizSysGateBankInfo> selectAll(BizSysGateBankInfo info) {
		QueryWrapper queryWrapper = new QueryWrapper();
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public List<BizSysGateBankInfo> getBankName(String bizSysId) {
		return baseMapper.getBankName(bizSysId);
	}

	@Override
	public boolean save(BizSysGateBankInfo entity) {
		// 生成主键
		String id = sequence.nextNo();
		entity.setId(id);
//        entity.setRouteId(id);
		entity.setStatus(ParamResolver.getStr("ROUTE_STATUS"));
		// 创建时间
		LocalDateTime currentTime = LocalDateTime.now();
		entity.setCrtTime(currentTime);
		entity.setUpdTime(currentTime);
		return super.save(entity);
	}

	@Override
    public boolean updateById(BizSysGateBankInfo entity) {
        // 修改时间
        LocalDateTime currentTime = LocalDateTime.now();
        entity.setUpdTime(currentTime);
        return super.updateById(entity);
    }



}
