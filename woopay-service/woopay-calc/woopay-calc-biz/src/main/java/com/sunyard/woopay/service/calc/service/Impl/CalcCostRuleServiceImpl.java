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
package com.sunyard.woopay.service.calc.service.Impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CalcCostRule;
import com.sunyard.woopay.data.mapper.CalcCostRuleMapper;
import com.sunyard.woopay.service.calc.service.CalcCostRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 计费规则信息表
 *
 * @author pigx code generator
 * @date 2021-12-05 18:10:14
 */
@Service
public class CalcCostRuleServiceImpl extends ServiceImpl<CalcCostRuleMapper, CalcCostRule> implements CalcCostRuleService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public Boolean saveRule(CalcCostRule calcCostRule) {
		calcCostRule.setRuleId(sequence.nextNo());
		calcCostRule.setDeletedFlag(ParamResolver.getStr("DELETED_FLAG"));
		calcCostRule.setCreatedTime(LocalDateTime.now());
		return SqlHelper.retBool(baseMapper.insert(calcCostRule));
	}

	@Override
	public Boolean updateRule(CalcCostRule calcCostRule) {
		UpdateWrapper<CalcCostRule> updateWrapper = new UpdateWrapper<>();
		updateWrapper.set("UPDATED_TIME", LocalDateTime.now());
		return SqlHelper.retBool(baseMapper.updateById(calcCostRule));
	}
}
