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
package com.sunyard.woopay.service.core.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.admin.api.entity.SysDict;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.DictPo;
import io.lettuce.core.dynamic.annotation.Param;

import java.awt.*;
import java.util.List;

/**
 * 字典表
 *
 * @author woopay
 * @date 2019/03/19
 */
public interface SysDictService extends IService<SysDict> {

	/**
	 * 更新字典
	 * @param sysDict 字典
	 * @return
	 */
	R updateDict(SysDict sysDict);

	Page listPage(Page page, SysDict sysDict);

	List<DictPo> selectProvince();

	List<DictPo> selectCity(String provinceId);

	List<DictPo> selectAreas(String cityId);

	List<DictPo> selectBankCode();

	List<DictPo> selectCategory();

	List<DictPo> selectIndustry();

	List<DictPo> selectIndustryBelong();

	List<DictPo> selectIndustryIncome();

}
