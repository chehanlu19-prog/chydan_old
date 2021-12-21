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

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreOrganBizConf;
import com.sunyard.woopay.data.entity.CorePayMethInfo;
import com.sunyard.woopay.data.mapper.CoreOrganBizConfMapper;
import com.sunyard.woopay.service.core.dto.req.InnerPayMethInfoQueryDto;
import com.sunyard.woopay.service.core.service.CoreOrganBizConfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 机构业务配置
 *
 * @author pigx code generator
 * @date 2021-11-19 15:26:46
 */
@Service
public class CoreOrganBizConfServiceImpl extends ServiceImpl<CoreOrganBizConfMapper, CoreOrganBizConf> implements CoreOrganBizConfService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private CoreOrganBizConfMapper coreOrganBizConfMapper;

	@Override
	public R<String> saveInfo(CoreOrganBizConf coreOrganBizConf) {
		QueryWrapper<CoreOrganBizConf> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("ORGAN_ID", coreOrganBizConf.getOrganId());
		queryWrapper.eq("GALLERY_ID", coreOrganBizConf.getGalleryId());
		queryWrapper.eq("PAY_CHANNEL", coreOrganBizConf.getPayChannel());
		queryWrapper.eq("PAY_METH_ID", coreOrganBizConf.getPayMethId());
		queryWrapper.eq("DELETED_FLAG", "0");
		Integer countRoute = baseMapper.selectCount(queryWrapper);
		if (countRoute > 0) {
			return R.failed("配置已存在，不允许新增");
		}

		coreOrganBizConf.setId(sequence.nextNo());
		coreOrganBizConf.setCreatedTime(LocalDateTime.now());
		coreOrganBizConf.setDeletedFlag("0");
		boolean result = SqlHelper.retBool(baseMapper.insert(coreOrganBizConf));
		if (result) {
			return R.ok("新增成功");
		}
		return R.failed("新增失败");
	}

	@Override
	public Boolean updateInfo(CoreOrganBizConf coreOrganBizConf) {
		coreOrganBizConf.setUodatedTime(LocalDateTime.now());
		return SqlHelper.retBool(baseMapper.updateById(coreOrganBizConf));
	}

	@Override
	public Boolean deleteById(String id) {
		CoreOrganBizConf coreOrganBizConf=new CoreOrganBizConf();
		coreOrganBizConf.setId(id);
		coreOrganBizConf.setDeletedFlag("1");
		return SqlHelper.retBool(baseMapper.updateById(coreOrganBizConf));
	}

	@Override
	public List<CorePayMethInfo> queryPayMethInfoByCondition(InnerPayMethInfoQueryDto reqDto) {
		CoreOrganBizConf coreOrganBizConf = new CoreOrganBizConf();
		BeanUtil.copyProperties(reqDto, coreOrganBizConf);
		List<CorePayMethInfo> corePayMethInfoList = coreOrganBizConfMapper.queryPayMeth(coreOrganBizConf);
		return corePayMethInfoList;
	}

	@Override
	public Page<CoreOrganBizConf> pageList(Page page, CoreOrganBizConf coreOrganBizConf) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq(coreOrganBizConf.getOrganId()!=null,"organ_id",coreOrganBizConf.getOrganId())
				.eq(coreOrganBizConf.getGalleryId()!=null,"gallery_id",coreOrganBizConf.getGalleryId())
				.eq(coreOrganBizConf.getPayChannel()!=null,"pay_channel",coreOrganBizConf.getPayChannel())
				.eq(coreOrganBizConf.getPayMethId()!=null,"pay_meth_id",coreOrganBizConf.getPayMethId())
				.eq(coreOrganBizConf.getStatus()!=null,"status",coreOrganBizConf.getStatus())
				.eq("deleted_flag",ParamResolver.getStr("DELETE_FLAG"));
		queryWrapper.orderByDesc("id");
		return baseMapper.selectPage(page,queryWrapper);
	}
}
