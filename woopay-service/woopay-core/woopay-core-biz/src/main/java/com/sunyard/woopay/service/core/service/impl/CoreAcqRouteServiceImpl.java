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
import com.sunyard.woopay.data.entity.CoreAcqRoute;
import com.sunyard.woopay.data.mapper.CoreAcqRouteMapper;

import com.sunyard.woopay.service.core.service.CoreAcqRouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 收单路由
 *
 * @author pigx code generator
 * @date 2021-11-19 16:30:57
 */
@Service
public class CoreAcqRouteServiceImpl extends ServiceImpl<CoreAcqRouteMapper, CoreAcqRoute> implements CoreAcqRouteService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public Page<CoreAcqRoute> pageInfo(Page page, CoreAcqRoute coreAcqRoute) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq(coreAcqRoute.getId()!=null,"id",coreAcqRoute.getId())
				.eq(coreAcqRoute.getMerchantId()!=null,"merchant_id",coreAcqRoute.getMerchantId())
				.eq(coreAcqRoute.getGalleryId()!=null,"gallery_id",coreAcqRoute.getGalleryId())
				.eq(coreAcqRoute.getFunderId()!=null,"funder_id",coreAcqRoute.getFunderId())
				.eq(coreAcqRoute.getFlagStatus()!=null,"flag_status",coreAcqRoute.getFlagStatus())
				.eq("deleted_flag",ParamResolver.getStr("DELETE_FLAG"));
		queryWrapper.orderByDesc("id");

		return baseMapper.selectPage(page,queryWrapper);
	}

	@Override
	public Boolean saveInfo(CoreAcqRoute coreAcqRoute) {
		coreAcqRoute.setId(sequence.nextNo());
		coreAcqRoute.setDeletedFlag(ParamResolver.getStr("DELETE_FLAG"));
		coreAcqRoute.setCreatedTime(LocalDateTime.now());
		coreAcqRoute.setUpdatedTime(LocalDateTime.now());
		return SqlHelper.retBool(baseMapper.insert(coreAcqRoute));	}

	@Override
	public Boolean updateInfo(CoreAcqRoute coreAcqRoute) {
		coreAcqRoute.setUpdatedTime(LocalDateTime.now());
		return SqlHelper.retBool(baseMapper.updateById(coreAcqRoute));
	}

	@Override
	public Boolean deleteInfo(String id) {
		CoreAcqRoute coreAcqRoute=new CoreAcqRoute();
		coreAcqRoute.setGalleryId(id);
		coreAcqRoute.setDeletedFlag(ParamResolver.getStr("DELETED_FLAG"));
		return SqlHelper.retBool(baseMapper.updateById(coreAcqRoute));
	}

	@Override
	public Boolean checkRoute(CoreAcqRoute coreAcqRoute) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq(coreAcqRoute.getGalleryId()!=null,"gallery_id",coreAcqRoute.getGalleryId())
				.eq(coreAcqRoute.getMerchantId()!=null,"merchant_id",coreAcqRoute.getMerchantId())
				.eq(coreAcqRoute.getFunderId()!=null,"funder_id",coreAcqRoute.getFunderId())
				.eq(coreAcqRoute.getFlagStatus()!=null,"flag_status",coreAcqRoute.getFlagStatus())
				.eq("deleted_flag",ParamResolver.getStr("DELETE_FLAG"));

		return SqlHelper.retBool(baseMapper.selectCount(queryWrapper));
	}
}
