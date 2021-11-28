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
package com.sunyard.woopay.credit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.credit.entity.CrStageDetailRule;
import com.sunyard.woopay.credit.mapper.CrStageDetailRuleMapper;
import com.sunyard.woopay.credit.service.CrStageDetailRuleService;
import org.springframework.stereotype.Service;

/**
 * 分期规则明细表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:07
 */
@Service
public class CrStageDetailRuleServiceImpl extends ServiceImpl<CrStageDetailRuleMapper, CrStageDetailRule> implements CrStageDetailRuleService {

	@Override
	public CrStageDetailRule getRuleContent(CrStageDetailRule crStageDetailRule) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("RULE_DETAIL_ID",crStageDetailRule.getRuleDetailId());
		return baseMapper.selectOne(queryWrapper);
	}
}
