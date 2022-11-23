/*
 *
 *      Copyright (c) 2018-2025, woopay All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the pig4cloud.com developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: woopay
 *
 */

package com.sunyard.woopay.service.core.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import com.sunyard.woopay.service.core.service.SysDictService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * TODO demo 使用
 *
 * <p>
 * 字典表 前端控制器
 * </p>
 *
 * @author woopay
 * @since 2019-03-19
 */
@RestController
@AllArgsConstructor
@RequestMapping("/coredict")
@Api(value = "核心字典管理", tags = "内部接口-核心字典管理模块")
public class SysDictController {

	private final SysDictService sysDictService;

	@Autowired
	private CoreOrganInfoService coreOrganInfoService;



	@ApiOperation(value = "省份字典", notes = "省份字典")
	@GetMapping("/dictProvince")
	@Inner(value = false)
	public R selectProvince(){
		return R.ok(sysDictService.selectProvince());
	}

	@ApiOperation(value = "城市字典", notes = "城市字典")
	@GetMapping("/dictCity")
	@Inner(value = false)
	public R selectCity(@RequestParam("provinceId") String provinceId){
		return R.ok(sysDictService.selectCity(provinceId));
	}

	@ApiOperation(value = "区/县字典", notes = "区/县字典")
	@GetMapping("/dictAreas")
	@Inner(value = false)
	public R selectAreas(@RequestParam("cityId") String cityId){
		return R.ok(sysDictService.selectAreas(cityId));
	}


	@ApiOperation(value = "银行编码(绑定银行id)字典", notes = "银行编码(绑定银行id)字典")
	@GetMapping("/selectBankCode")
	@Inner(value = false)
	public R selectBankCode(){
		return R.ok(sysDictService.selectBankCode());
	}

	@ApiOperation(value = "分类类别字典", notes = "分类类别字典")
	@GetMapping("/selectCategory")
	@Inner(value = false)
	public R selectCity(){
		return R.ok(sysDictService.selectCategory());
	}

	@ApiOperation(value = "通用行业代码字典", notes = "通用行业代码字典")
	@GetMapping("/selectIndustry")
	@Inner(value = false)
	public R selectAreas(){
		return R.ok(sysDictService.selectIndustry());
	}

	@ApiOperation(value = "行业代码字典", notes = "行业代码字典")
	@GetMapping("/selectIndustryBelong")
	@Inner(value = false)
	public R selectIndustryBelong(){
		return R.ok(sysDictService.selectIndustryBelong());
	}

	@ApiOperation(value = "通用行业代码字典---微信进件时的下拉框", notes = "通用行业代码字典---微信进件时的下拉框")
	@GetMapping("/selectIndustryIncome")
	@Inner(value = false)
	public R selectIndustryIncome(){
		return R.ok(sysDictService.selectIndustryIncome());
	}


	@ApiOperation(value = "通用行业代码字典---微信进件时的下拉框", notes = "通用行业代码字典---微信进件时的下拉框")
	@GetMapping("/selectOragnInfo")
	@Inner(value = false)
	public R selectOragnInfo(){
		return R.ok(coreOrganInfoService.selectDic(""));
	}
}
