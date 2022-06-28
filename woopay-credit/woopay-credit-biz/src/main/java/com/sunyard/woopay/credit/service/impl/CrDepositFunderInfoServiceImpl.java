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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.BlngSrcTpEnum;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.mapper.CrDepositFunderInfoMapper;
import com.sunyard.woopay.credit.sendFunder.util.StringUtil;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 保证金资方统计信息表
 *
 * @author pigx code generator
 * @date 2022-04-28 10:32:42
 */
@Service
@Slf4j
public class CrDepositFunderInfoServiceImpl extends ServiceImpl<CrDepositFunderInfoMapper, CrDepositFunderInfo> implements CrDepositFunderInfoService {

	@Override
	public int updateByFunderId(CrDepositFunderInfo crDepositFunderInfo) {

		UpdateWrapper<CrDepositFunderInfo> wrapper = new UpdateWrapper<>();
		wrapper.set("funder_name", crDepositFunderInfo.getFunderName())
				.set("total_amt", crDepositFunderInfo.getTotalAmt())
				.set("usable_amt", crDepositFunderInfo.getUsableAmt())
				.set("frozen_amt", crDepositFunderInfo.getFrozenAmt())
				.eq("funder_id", crDepositFunderInfo.getFunderId())
				.eq("operator", BlngSrcTpEnum.FUNDER.getCode());
		return baseMapper.update(null, wrapper);
	}

	@Override
	public List<CrDepositFunderInfo> queryAll(String operator) {
		QueryWrapper<CrDepositFunderInfo> wrapper = new QueryWrapper<>();
		if (StringUtil.isNotEmpty(operator)){
			if (BlngSrcTpEnum.FUNDER.getCode().equals(operator)){
				//资方统计的
				wrapper.eq("operator", BlngSrcTpEnum.FUNDER.getCode());
			}else {
				//平台统计的
				wrapper.eq("operator", BlngSrcTpEnum.PLATFORM.getCode());
			}
		}else {
			//前端不传，查询平台统计的
			wrapper.eq("operator", BlngSrcTpEnum.PLATFORM.getCode());
		}
		return baseMapper.selectList(wrapper);
	}

	@Override
	public CrDepositFunderInfo queryOne(String funderId, String funderName) {
		QueryWrapper<CrDepositFunderInfo> wrapper = new QueryWrapper<>();
		//查询平台统计的保证金汇总信息
		wrapper.eq("operator", BlngSrcTpEnum.PLATFORM.getCode());
		if (StringUtil.isNotEmpty(funderId)) {

			wrapper.eq("funder_id", funderId);
		} else if (StringUtil.isNotEmpty(funderName)) {
			wrapper.eq("funder_name", funderName);
		}
		return baseMapper.selectOne(wrapper);
	}
}
