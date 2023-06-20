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
package com.sunyard.woopay.service.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.core.constant.enums.BlngSrcTpEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CalcCostRule;
import com.sunyard.woopay.data.mapper.CalcCostRuleMapper;
import com.sunyard.woopay.service.core.constant.CalcFeeTypeConst;
import com.sunyard.woopay.service.core.dto.resp.CalcCostRuleRespDto;
import com.sunyard.woopay.service.core.service.CalcCostRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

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

	@Autowired(required = false)
	private  CalcCostRuleMapper calcCostRuleMapper;

	@Override
	public R<String> saveRule(CalcCostRule calcCostRule) {
		QueryWrapper<CalcCostRule> queryWrapper = new QueryWrapper<>();
		// 校验规则名称是否重复
		queryWrapper.eq("RULE_NAME", calcCostRule.getRuleName());
		queryWrapper.eq("DELETED_FLAG","0");
		Integer ruleNameCount = baseMapper.selectCount(queryWrapper);
		if (ruleNameCount > 0) {
			return R.failed("规则名称已存在，不允许重复");
		}

		queryWrapper.clear();
		queryWrapper.eq("DELETED_FLAG", "0");
		queryWrapper.eq("TYPE", calcCostRule.getType());
		if(StringUtils.isNotEmpty(calcCostRule.getCategory())){
			queryWrapper.eq("category",calcCostRule.getCategory());
		}else {
			queryWrapper.isNull("category");
		}

		if (isPlatType(calcCostRule)) {
			queryWrapper.eq("BlNG_SRC_TYPE", BlngSrcTpEnum.PLATFORM.getCode());
		} else if (isMerchantType(calcCostRule)) {
			queryWrapper.eq("BlNG_SRC_ID", calcCostRule.getBlngSrcId());
		} else if (isFunderType(calcCostRule)) {
			queryWrapper.eq("BlNG_SRC_ID", calcCostRule.getBlngSrcId());
			queryWrapper.eq("BlNG_SRC_TYPE", BlngSrcTpEnum.FUNDER.getCode());
		}else {
			return R.failed("暂不支持该机构类型配置!");
		}

		// 平台服务费配置校验
		if (CalcFeeTypeConst.PALT_FEE_TYPE.equals(calcCostRule.getType())) {
			Integer result = baseMapper.selectCount(queryWrapper);
			if (result > 0) {
				log.info("平台服务费配置已存在，无法新增");
				return R.failed("平台服务费配置已存在，无法新增");
			}
		}

		// 退款备付金配置校验
		if (CalcFeeTypeConst.REFUND_FEE_TYPE.equals(calcCostRule.getType())) {
			Integer result = baseMapper.selectCount(queryWrapper);
			if (result > 0) {
				log.info("退款备付金手续费配置已存在，无法新增");
				return R.failed("退款备付金手续费配置已存在，无法新增");
			}
		}

		// 通道手续费配置校验
		if (CalcFeeTypeConst.GALLERY_FEE_TYPE.equals(calcCostRule.getType())) {
			queryWrapper.eq("PAY_METH_ID", calcCostRule.getPayMethId());
			queryWrapper.eq(isNotEmpty(calcCostRule.getBlngGalleryNo()),
					"BLNG_GALLERY_NO", calcCostRule.getBlngGalleryNo());
			queryWrapper.eq(isNotEmpty(calcCostRule.getPayChannel()),
					"PAY_CHANNEL", calcCostRule.getPayChannel());
			Integer result = baseMapper.selectCount(queryWrapper);
			if (result > 0) {
				log.info("通道手续费配置已存在，无法新增");
				return R.failed("通道手续费配置已存在，无法新增");
			}
		}

		// 提现手续费平台默认配置校验
		if (CalcFeeTypeConst.WITHDRAWAL_FEE_TYPE.equals(calcCostRule.getType())) {
			queryWrapper.eq("PAY_METH_ID", calcCostRule.getPayMethId());
			queryWrapper.eq(isNotEmpty(calcCostRule.getBlngGalleryNo()),
					"BLNG_GALLERY_NO", calcCostRule.getBlngGalleryNo());
			queryWrapper.eq(isNotEmpty(calcCostRule.getPayChannel()),
					"PAY_CHANNEL", calcCostRule.getPayChannel());
			Integer result = baseMapper.selectCount(queryWrapper);
			if (result > 0) {
				log.info("提现手续费平台默认配置已存在，无法新增");
				return R.failed("提现手续费平台默认配置已存在，无法新增");
			}
		}
		// 资方息费配置校验
		if (CalcFeeTypeConst.BENEFIT_FEE_TYPE.equals(calcCostRule.getType())) {
			Integer result = baseMapper.selectCount(queryWrapper);
			if (result > 0) {
				log.info("资方息费配置已存在，无法新增");
				return R.failed("资方息费配置已存在，无法新增");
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
		queryWrapper.eq("DELETED_FLAG","0");
		return SqlHelper.retBool(baseMapper.selectCount(queryWrapper));
	}

	@Override
	public List<CalcCostRuleRespDto> download() {
		List<CalcCostRule> list = calcCostRuleMapper.download();
		List<CalcCostRuleRespDto> collect = list.stream()
				.map(calcCostRule -> {
					CalcCostRuleRespDto respDto = BeanUtils.copyProperties(calcCostRule, CalcCostRuleRespDto.class);
					respDto.setCreatedTime(calcCostRule.getCreatedTime() != null ?
							calcCostRule.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "-");
					respDto.setUpdatedTime(calcCostRule.getUpdatedTime() != null ?
							calcCostRule.getUpdatedTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "-");
					return respDto;
				}).collect(Collectors.toList());
		return collect;
	}

	private boolean isPlatType(CalcCostRule calcCostRule) {
		return BlngSrcTpEnum.PLATFORM.getCode().equals(calcCostRule.getBlngSrcType());
	}

	private boolean isMerchantType(CalcCostRule calcCostRule) {
		return BlngSrcTpEnum.MERCHANT.getCode().equals(calcCostRule.getBlngSrcType());
	}

	private boolean isFunderType(CalcCostRule calcCostRule) {
		return BlngSrcTpEnum.FUNDER.getCode().equals(calcCostRule.getBlngSrcType());
	}
}
