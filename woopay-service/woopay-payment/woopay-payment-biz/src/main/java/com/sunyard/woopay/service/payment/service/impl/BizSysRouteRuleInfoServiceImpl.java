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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.payment.entity.BizSysGateBankInfo;
import com.sunyard.woopay.service.payment.entity.BizSysMchChannelConf;
import com.sunyard.woopay.service.payment.entity.BizSysRouteRuleInfo;
import com.sunyard.woopay.service.payment.mapper.BizSysRouteRuleInfoMapper;
import com.sunyard.woopay.service.payment.po.DictPo;
import com.sunyard.woopay.service.payment.service.BizSysRouteRuleInfoService;
import com.sunyard.woopay.service.payment.vo.BizSysRouteRuleInfoVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 业务系统路由规则信息表
 *
 * @author pigx code generator
 * @date 2020-12-18 15:46:58
 */
@Service
public class BizSysRouteRuleInfoServiceImpl extends ServiceImpl<BizSysRouteRuleInfoMapper, BizSysRouteRuleInfo> implements BizSysRouteRuleInfoService {
	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;


	@Override
	public IPage<BizSysRouteRuleInfoVo> selectPageVo(Page<BizSysRouteRuleInfoVo> page, String routeId,String bizSysId) {
		return baseMapper.selectPageVo(page, routeId,bizSysId);
	}

	@Override
	public List<DictPo> selectDistinctGateChnId(String bizSysId) {

		List<BizSysMchChannelConf> bizSysMchChannelConfs = baseMapper.selectDistinctGateChnId(bizSysId);
		List<DictPo> dictPoList = new ArrayList<>();
		bizSysMchChannelConfs.forEach(item -> {
			dictPoList.add(new DictPo(item.getGateChnId(), item.getGateChnName()));
		});
		return dictPoList;
	}

	@Override
	public List<DictPo> selectDistinctGateBankName() {
		List<BizSysGateBankInfo> bizSysGateBankInfos = baseMapper.selectDistinctGateBankName();
		List<DictPo> dictPoList = new ArrayList<>();
		bizSysGateBankInfos.forEach(item -> {
			dictPoList.add(new DictPo(item.getGateBankId(), item.getGateBankName()));
		});
		return dictPoList;
	}

	@Override
	public boolean save(BizSysRouteRuleInfo entity) {
		// 生成主键

		String id = sequence.nextNo();
                                                                                                                                                                                                                                                		entity.setId(id);
		entity.setRouteRuleId(id);
		entity.setStatus(ParamResolver.getStr("ROUTE_STATUS"));
		// 创建时间
		entity.setProbability(100d);
		LocalDateTime currentTime = LocalDateTime.now();
		entity.setCrtTime(currentTime);
		entity.setUpdTime(currentTime);
		return super.save(entity);
	}

	@Override
	public boolean updateById(BizSysRouteRuleInfo entity) {
		entity.setUpdTime(LocalDateTime.now());
		return super.updateById(entity);
	}

	public Boolean removeById(String id) {
		return baseMapper.removeById(id);
	}
}
