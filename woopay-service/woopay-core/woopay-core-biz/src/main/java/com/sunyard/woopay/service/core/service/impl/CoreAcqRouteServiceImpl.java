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
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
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
				.eq(true,"deleted_flag",ParamResolver.getStr("DELETE_FLAG"))
				.orderByDesc("created_time");
		return baseMapper.selectPage(page,queryWrapper);
	}

	@Override
	public R<String> saveInfo(CoreAcqRoute coreAcqRoute) {
		QueryWrapper<CoreAcqRoute> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("MERCHANT_ID", coreAcqRoute.getMerchantId());
		queryWrapper.eq("GALLERY_ID", coreAcqRoute.getGalleryId());
		queryWrapper.eq("FUNDER_ID", coreAcqRoute.getFunderId());

		Integer countRoute = baseMapper.selectCount(queryWrapper);
		if (countRoute > 0) {
			return R.failed("配置已存在，不允许新增");
		}
		coreAcqRoute.setId(sequence.nextNo());
		coreAcqRoute.setDeletedFlag("0");
		coreAcqRoute.setCreatedTime(LocalDateTime.now());
		boolean result = SqlHelper.retBool(baseMapper.insert(coreAcqRoute));
		if (result) {
			return R.ok("新增成功");
		}
		return R.failed("新增失败");
	}

	@Override
	public Boolean updateInfo(CoreAcqRoute coreAcqRoute) {
		coreAcqRoute.setUpdatedTime(LocalDateTime.now());
		return SqlHelper.retBool(baseMapper.updateById(coreAcqRoute));
	}

	@Override
	public Boolean deleteInfo(String id) {
		CoreAcqRoute coreAcqRoute=new CoreAcqRoute();
		coreAcqRoute.setId(id);
		coreAcqRoute.setDeletedFlag("1");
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
