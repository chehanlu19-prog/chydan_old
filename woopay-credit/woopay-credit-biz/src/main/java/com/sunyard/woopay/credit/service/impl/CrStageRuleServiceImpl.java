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
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.core.constant.enums.CreditStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.entity.CrStageRule;
import com.sunyard.woopay.credit.mapper.CrStageRuleMapper;
import com.sunyard.woopay.credit.service.CrStageRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 分期规则表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:13
 */
@Service
public class CrStageRuleServiceImpl extends ServiceImpl<CrStageRuleMapper, CrStageRule> implements CrStageRuleService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public CrStageRule getRuleDetailId(CrStageRule crStageRule) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("RULE_ID",crStageRule.getRuleId());
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public CrStageRule queryByRuleSource(String sourceType,String source) {
		QueryWrapper queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("RULE_SOURCE_TYPE",sourceType);
		if(sourceType.equals("M")){
			queryWrapper.eq("RULE_SOURCE",source);
		}
		return baseMapper.selectOne(queryWrapper);
	}

    @Override
    public R saveRule(CrStageRule crStageRule) {

		//校验分期规则是否存在
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq("RULE_SOURCE",crStageRule.getRuleSource());
		queryWrapper.eq("RULE_SOURCE_TYPE",crStageRule.getRuleSourceType());
		queryWrapper.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());
		if (SqlHelper.retBool(baseMapper.selectCount(queryWrapper))){
			return R.failed("该机构已存在分期规则");
		}
		crStageRule.setRuleId(sequence.nextNo());
		crStageRule.setDeletedFlag(CreditStatusEnum.UNDELETED.getCode());
		crStageRule.setCreatedTime(LocalDateTime.now());
		crStageRule.setUpdatedTime(LocalDateTime.now());
		Boolean info = SqlHelper.retBool(baseMapper.insert(crStageRule));
		if (info){
			return R.ok(null,"添加成功");
		}else {
			return R.failed("添加失败");
		}
    }

}
