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
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.credit.dto.req.CrFunderCntFeeRuleDto;
import com.sunyard.woopay.credit.entity.CrFunderCntFeeRule;
import com.sunyard.woopay.credit.mapper.CrFunderCntFeeRuleMapper;
import com.sunyard.woopay.credit.service.CrFunderCntFeeRuleService;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

/**
 * 资方计费规则
 *
 * @author pigx code generator
 * @date 2022-05-19 14:43:45
 */
@Service
public class CrFunderCntFeeRuleServiceImpl extends ServiceImpl<CrFunderCntFeeRuleMapper, CrFunderCntFeeRule> implements CrFunderCntFeeRuleService {

	@Override
	public Page<CrFunderCntFeeRule> pageList(Page page, CrFunderCntFeeRuleDto crFunderCntFeeRule) {

		QueryWrapper<CrFunderCntFeeRule> wrapper = new QueryWrapper<>();
		wrapper.eq("deleted_flag", "0")
				.orderByDesc("id");
		return baseMapper.selectPage(page, wrapper);
	}

	@Override
	public Rresult loginDel(long id) {

		UpdateWrapper<CrFunderCntFeeRule> updateWrapper = new UpdateWrapper<>();
		updateWrapper.set("deleted_flag", "1")
				.eq("id", id)
				.eq("deleted_flag", "0");

		int i = baseMapper.update(null, updateWrapper);
		if (i > 0) {
			return Rresult.ok("删除成功");
		}
		return Rresult.failed("删除失败");
	}

	@Override
	public Rresult updateRule(CrFunderCntFeeRule rule) {
		UpdateWrapper<CrFunderCntFeeRule> wrapper = new UpdateWrapper<>();

		WoopayUser woopayUser = SecurityUtils.getUser();
		wrapper.set("deposit_ratio", rule.getDepositRatio())
				.set("deposit_prerev_ratio", rule.getDepositPrerevRatio())
				.set("deposit_adequate_ratio", rule.getDepositAdequateRatio())
				.set("min_usable_amt", rule.getMinUsableAmt())
				.set("interest_ratio", rule.getInterestRatioRule())
				.eq("funder_id", rule.getFunderId())
				.eq("deleted_flag", "0");
		if (woopayUser != null){
			if (StringUtils.isNotEmpty(woopayUser.getUsername())){
				wrapper.set("operator",woopayUser.getUsername());
			}
		}

		int i = baseMapper.update(null, wrapper);
		if (i > 0) {
			return Rresult.ok("更新成功");
		}
		return Rresult.failed("更新失败");
	}
}
