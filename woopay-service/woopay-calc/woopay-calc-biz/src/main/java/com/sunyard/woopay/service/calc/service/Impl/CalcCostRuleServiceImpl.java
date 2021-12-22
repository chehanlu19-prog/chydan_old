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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.core.constant.enums.BlngSrcTpEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CalcCostRule;
import com.sunyard.woopay.data.mapper.CalcCostRuleMapper;
import com.sunyard.woopay.service.calc.constant.CalcFeeTypeConst;
import com.sunyard.woopay.service.calc.service.CalcCostRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static com.sunyard.woopay.common.core.util.StringUtils.isNotEmpty;

/**
 * 计费规则信息表
 *
 * @author pigx code generator
 * @date 2021-12-05 18:10:14
 */
@Service
@Slf4j
public class CalcCostRuleServiceImpl extends ServiceImpl<CalcCostRuleMapper, CalcCostRule> implements CalcCostRuleService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public R<String> saveRule(CalcCostRule calcCostRule) {
		QueryWrapper<CalcCostRule> queryWrapper = new QueryWrapper<>();
		// 平台服务费配置唯一校验
		if (CalcFeeTypeConst.PALT_FEE_TYPE.equals(calcCostRule.getType()) &&
				BlngSrcTpEnum.PLATFORM.getCode().equals(calcCostRule.getBlngSrcType())) {
			queryWrapper.eq("BlNG_SRC_TYPE", BlngSrcTpEnum.PLATFORM.getCode());
			queryWrapper.eq("TYPE", calcCostRule.getType());
			Integer result = baseMapper.selectCount(queryWrapper);
			if (result > 0) {
				log.info("平台服务费默认配置已存在，无法新增");
				return R.failed("平台服务费默认配置已存在，无法新增");
			}
		}

		// 退款备付金平台默认配置校验
		if (CalcFeeTypeConst.REFUND_FEE_TYPE.equals(calcCostRule.getType()) &&
				BlngSrcTpEnum.PLATFORM.getCode().equals(calcCostRule.getBlngSrcType())) {
			queryWrapper.eq("BlNG_SRC_TYPE", BlngSrcTpEnum.PLATFORM.getCode());
			queryWrapper.eq("TYPE", CalcFeeTypeConst.REFUND_FEE_TYPE);
			Integer result = baseMapper.selectCount(queryWrapper);
			if (result > 0) {
				log.info("退款备付金手续费平台默认配置已存在，无法新增");
				return R.failed("退款备付金手续费平台默认配置已存在，无法新增");
			}
		}

		// 通道手续费平台默认配置校验
		if (CalcFeeTypeConst.GALLERY_FEE_TYPE.equals(calcCostRule.getType()) &&
				BlngSrcTpEnum.PLATFORM.getCode().equals(calcCostRule.getBlngSrcType())) {
			queryWrapper.eq("BlNG_SRC_TYPE", BlngSrcTpEnum.PLATFORM.getCode());
			queryWrapper.eq("TYPE", calcCostRule.getType());
			queryWrapper.eq("PAY_METH_ID", calcCostRule.getPayMethId());
			queryWrapper.eq(isNotEmpty(calcCostRule.getPayChannel()),
					"PAY_CHANNEL", calcCostRule.getPayChannel());
			Integer result = baseMapper.selectCount(queryWrapper);
			if (result > 0) {
				log.info("通道手续费平台默认配置已存在，无法新增");
				return R.failed("通道手续费平台默认配置已存在，无法新增");
			}
		}

		// 提现手续费平台默认配置校验
		if (CalcFeeTypeConst.WITHDRAWAL_FEE_TYPE.equals(calcCostRule.getType()) &&
				BlngSrcTpEnum.PLATFORM.getCode().equals(calcCostRule.getBlngSrcType())) {
			queryWrapper.eq("BlNG_SRC_TYPE", BlngSrcTpEnum.PLATFORM.getCode());
			queryWrapper.eq("TYPE", calcCostRule.getType());
			queryWrapper.eq("PAY_METH_ID", calcCostRule.getPayMethId());
			queryWrapper.eq(isNotEmpty(calcCostRule.getPayChannel()),
					"PAY_CHANNEL", calcCostRule.getPayChannel());
			Integer result = baseMapper.selectCount(queryWrapper);
			if (result > 0) {
				log.info("提现手续费平台默认配置已存在，无法新增");
				return R.failed("提现手续费平台默认配置已存在，无法新增");
			}
		}
		calcCostRule.setRuleId(sequence.nextNo());
		calcCostRule.setDeletedFlag("0");
		calcCostRule.setCreatedTime(LocalDateTime.now());
		if (SqlHelper.retBool(baseMapper.insert(calcCostRule))) {
			return R.ok("新增成功");
		}
		return R.failed("新增失败");
	}

	@Override
	public Boolean updateRule(CalcCostRule calcCostRule) {
		calcCostRule.setUpdatedTime(LocalDateTime.now());
		return SqlHelper.retBool(baseMapper.updateById(calcCostRule));
	}

	@Override
	public Boolean deleteRule(String ruleId) {
		CalcCostRule calcCostRule = new CalcCostRule();
		calcCostRule.setRuleId(ruleId);
		calcCostRule.setDeletedFlag("1");
		calcCostRule.setUpdatedTime(LocalDateTime.now());

		return SqlHelper.retBool(baseMapper.updateById(calcCostRule));
	}

	@Override
	public Boolean checkRuleName(CalcCostRule calcCostRule) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq("RULE_NAME",calcCostRule.getRuleName());

		return SqlHelper.retBool(baseMapper.selectCount(queryWrapper));
	}
}
