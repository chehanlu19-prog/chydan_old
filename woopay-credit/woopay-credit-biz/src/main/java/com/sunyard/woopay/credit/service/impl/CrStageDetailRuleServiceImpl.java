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

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.CrStageDetailRuleDto;
import com.sunyard.woopay.credit.entity.CrStageDetailRule;
import com.sunyard.woopay.credit.mapper.CrStageDetailRuleMapper;
import com.sunyard.woopay.credit.service.CrStageDetailRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 分期规则明细表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:07
 */
@Service
public class CrStageDetailRuleServiceImpl extends ServiceImpl<CrStageDetailRuleMapper, CrStageDetailRule> implements CrStageDetailRuleService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public CrStageDetailRule getRuleContent(CrStageDetailRule crStageDetailRule) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("RULE_DETAIL_ID",crStageDetailRule.getRuleDetailId());
		return baseMapper.selectOne(queryWrapper);
	}

    @Override
    public List<CrStageDetailRule> selectDicAll() {
		QueryWrapper queryWrapper=new QueryWrapper();
		return baseMapper.selectList(queryWrapper);
    }

	@Override
	public Boolean saveRule(CrStageDetailRuleDto crStageDetailRuleDto) {
		CrStageDetailRule crStageDetailRule = new CrStageDetailRule();
		BeanUtils.copyProperties(crStageDetailRule,crStageDetailRule);
		crStageDetailRule.setRuleDetailId(sequence.nextNo());
		crStageDetailRule.setUpdatedUserId(crStageDetailRule.getCreatedUserId());
		crStageDetailRule.setRuleContent(JSONUtil.toJsonStr(crStageDetailRule.getRuleContent()));
		crStageDetailRule.setDeletedFlag(ParamResolver.getStr("DELETE_FLAG"));
		crStageDetailRule.setCreatedTime(LocalDateTime.now());
		crStageDetailRule.setUpdatedTime(LocalDateTime.now());
		return SqlHelper.retBool(baseMapper.insert(crStageDetailRule));
	}
}
