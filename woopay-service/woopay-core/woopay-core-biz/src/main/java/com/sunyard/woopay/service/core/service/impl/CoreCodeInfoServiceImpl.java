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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.data.entity.CoreCodeInfo;
import com.sunyard.woopay.data.mapper.CoreCodeInfoMapper;
import com.sunyard.woopay.data.po.StaticCodeFilePathQueryDto;
import com.sunyard.woopay.data.po.StoreStaticCodeDto;
import com.sunyard.woopay.service.core.service.CoreCodeInfoService;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 静态码信息表
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:22
 */
@Service
public class CoreCodeInfoServiceImpl extends ServiceImpl<CoreCodeInfoMapper, CoreCodeInfo> implements CoreCodeInfoService {

	@Autowired
	private CoreCodeInfoMapper coreCodeInfoMapper;

	/**
	 * 根据条件查询所有静态二维码信息
	 * @param organId
	 * @param storeId
	 * @return
	 */
	@Override
	public List<StoreStaticCodeDto> queryAllStaticCodeInfoByCondition(String organId, String storeId) {
		List<StoreStaticCodeDto> coreCodeInfoList = coreCodeInfoMapper.querAllStaticCodeInfoByCondition(organId, storeId);
		return coreCodeInfoList;
	}

	@Override
	@Transactional
	public int saveStaticCodeInfo(CoreCodeInfo coreCodeInfo) {
		return baseMapper.insert(coreCodeInfo);
	}

	@Override
	public StaticCodeFilePathQueryDto queryStaticCodeFile(String storeId) {
		return coreCodeInfoMapper.queryStaticCodeFile(storeId);
	}

}
