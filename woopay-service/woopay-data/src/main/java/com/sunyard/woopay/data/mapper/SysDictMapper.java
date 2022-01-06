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

package com.sunyard.woopay.data.mapper;

import com.sunyard.woopay.admin.api.entity.SysDict;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.data.entity.DictPo;
import io.lettuce.core.dynamic.annotation.Param;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 字典表 Mapper 接口
 * </p>
 *
 * @author woopay
 * @since 2017-11-19
 */
@Mapper
public interface SysDictMapper extends WoopayBaseMapper<SysDict> {
	List<DictPo> selectProvince();

	List<DictPo> selectCity(@Param("provinceId") String provinceId);

	List<DictPo> selectAreas(@Param("cityId") String cityId);

	List<DictPo> selectBankCode(@Param("bankName") String bankName);

	List<DictPo> selectCategory(@Param("categoryName") String categoryName);

	List<DictPo> selectIndustry(@Param("industryName") String industryName);

	List<DictPo> selectIndustryBelong(@Param("industryName") String industryName);

	List<DictPo> selectIndustryIncome(@Param("industryName") String industryName);
}
