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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.admin.api.entity.SysDict;
import com.sunyard.woopay.common.core.constant.enums.DictTypeEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.DictPo;
import com.sunyard.woopay.data.mapper.SysDictMapper;
import com.sunyard.woopay.service.core.service.SysDictService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 字典表
 *
 * @author woopay
 * @date 2019/03/19
 */
@Service
@AllArgsConstructor
public class SysDictServiceImpl extends ServiceImpl<SysDictMapper, SysDict> implements SysDictService {

	/**
	 * 更新字典
	 * @param dict 字典
	 * @return
	 */
	@Override
	public R updateDict(SysDict dict) {
		SysDict sysDict = this.getById(dict.getId());
		// 系统内置
		if (DictTypeEnum.SYSTEM.getType().equals(sysDict.getSystem())) {
			return R.failed("系统内置字典不能修改");
		}
		return R.ok(this.updateById(dict));
	}

	@Override
	public Page listPage(Page page, SysDict sysDict) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.like(sysDict.getType()!=null,"type",sysDict.getType())
				.eq(sysDict.getSystem()!=null,"system",sysDict.getSystem());
		return baseMapper.selectPage(page,queryWrapper);
	}

	@Override
	public List<DictPo> selectProvince() {
		return baseMapper.selectProvince();
	}

	@Override
	public List<DictPo> selectCity(String provinceId) {
		return baseMapper.selectCity(provinceId);
	}

	@Override
	public List<DictPo> selectAreas(String cityId) {
		return baseMapper.selectAreas(cityId);
	}

	@Override
	public List<DictPo> selectBankCode() {
		return baseMapper.selectBankCode(null);
	}

	@Override
	public List<DictPo> selectCategory() {
		return baseMapper.selectCategory(null);
	}

	@Override
	public List<DictPo> selectIndustry() {
		return baseMapper.selectIndustry(null);
	}

	@Override
	public List<DictPo> selectIndustryBelong() {
		return baseMapper.selectIndustryBelong(null);
	}

	@Override
	public List<DictPo> selectIndustryIncome() {
		return baseMapper.selectIndustryIncome(null);
	}

}
