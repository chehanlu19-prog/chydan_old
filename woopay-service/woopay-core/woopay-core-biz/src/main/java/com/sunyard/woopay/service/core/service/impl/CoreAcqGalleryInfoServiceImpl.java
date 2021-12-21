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
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreAcqGalleryInfo;
import com.sunyard.woopay.data.mapper.CoreAcqGalleryInfoMapper;
import com.sunyard.woopay.service.core.service.CoreAcqGalleryInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 收单通道信息
 *
 * @author pigx code generator
 * @date 2021-11-19 16:29:27
 */
@Service
public class CoreAcqGalleryInfoServiceImpl extends ServiceImpl<CoreAcqGalleryInfoMapper, CoreAcqGalleryInfo> implements CoreAcqGalleryInfoService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public Page<CoreAcqGalleryInfo> pageInfo(Page page,CoreAcqGalleryInfo coreAcqGalleryInfo) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq(coreAcqGalleryInfo.getGalleryId()!=null,"gallery_id",coreAcqGalleryInfo.getGalleryId())
				.like(coreAcqGalleryInfo.getGalleryName()!=null,"gallery_name",coreAcqGalleryInfo.getGalleryName())
				.eq(coreAcqGalleryInfo.getStatus()!=null,"status",coreAcqGalleryInfo.getStatus())
				.eq("deleted_flag",ParamResolver.getStr("DELETE_FLAG"));
		queryWrapper.orderByDesc("gallery_id");
		return baseMapper.selectPage(page,queryWrapper);
	}

	@Override
	public Boolean saveInfo(CoreAcqGalleryInfo coreAcqGalleryInfo) {
		coreAcqGalleryInfo.setGalleryId(sequence.nextNo());
		//获取参数管理的"默认状态"
		coreAcqGalleryInfo.setStatus(ParamResolver.getStr("CORE_ORGAN_STATUS"));
		coreAcqGalleryInfo.setCreatedTime(LocalDateTime.now());
		coreAcqGalleryInfo.setUpdatedTime(LocalDateTime.now());
		coreAcqGalleryInfo.setDeletedFlag(ParamResolver.getStr("DELETE_FLAG"));
		return SqlHelper.retBool(baseMapper.insert(coreAcqGalleryInfo));
	}

	@Override
	public Boolean updateInfo(CoreAcqGalleryInfo coreAcqGalleryInfo) {
		coreAcqGalleryInfo.setUpdatedTime(LocalDateTime.now());
		return SqlHelper.retBool(baseMapper.updateById(coreAcqGalleryInfo));
	}

	@Override
	public Boolean checkName(CoreAcqGalleryInfo coreAcqGalleryInfo) {

		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq("gallery_name",coreAcqGalleryInfo.getGalleryName());
		queryWrapper.eq("DELETED_FLAG", "0");
		return SqlHelper.retBool(baseMapper.selectCount(queryWrapper));

	}

	@Override
	public Boolean deleteInfo(String id) {
		CoreAcqGalleryInfo coreAcqGalleryInfo=new CoreAcqGalleryInfo();
		coreAcqGalleryInfo.setGalleryId(id);
		coreAcqGalleryInfo.setDeletedFlag(ParamResolver.getStr("DELETED_FLAG"));
		return SqlHelper.retBool(baseMapper.updateById(coreAcqGalleryInfo));
	}

	@Override
	public List<CoreAcqGalleryInfo> selectDic() {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq("DELETED_FLAG", "0");
		return baseMapper.selectList(queryWrapper);
	}
}
