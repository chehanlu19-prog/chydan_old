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
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreCodeBindInfo;
import com.sunyard.woopay.data.entity.CoreCodeInfo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.mapper.CoreCodeBindInfoMapper;
import com.sunyard.woopay.data.mapper.CoreCodeInfoMapper;
import com.sunyard.woopay.data.mapper.CoreStoreInfoMapper;
import com.sunyard.woopay.service.core.service.CoreStoreInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 门店信息表
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:29
 */
@Service
@Slf4j
public class CoreStoreInfoServiceImpl extends ServiceImpl<CoreStoreInfoMapper, CoreStoreInfo> implements CoreStoreInfoService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private CoreCodeBindInfoMapper coreCodeBindInfoMapper;

	@Autowired
	private CoreCodeInfoMapper coreCodeInfoMapper;

	@Override
	public Page<CoreStoreInfo> pageInfo(Page page,CoreStoreInfo coreStoreInfo) {
		QueryWrapper<CoreStoreInfo> queryWrapper=new QueryWrapper<>();
		queryWrapper.eq(coreStoreInfo.getOrganId()!=null,"organ_id",coreStoreInfo.getOrganId()).
				eq(coreStoreInfo.getStoreId()!=null,"store_id",coreStoreInfo.getStoreId()).
				likeLeft(coreStoreInfo.getStoreName()!=null,"store_name",coreStoreInfo.getStoreName()).orderByAsc("id");
		queryWrapper.eq("DELETED_FLAG","0");
		return baseMapper.selectPage(page,queryWrapper);
	}

	@Override
	public R<String> saveInfo(CoreStoreInfo coreStoreInfo) {
		QueryWrapper<CoreStoreInfo> queryWrapper=new QueryWrapper<>();
		queryWrapper.eq("organ_id",coreStoreInfo.getOrganId());
		queryWrapper.eq("store_id",coreStoreInfo.getStoreId());
		CoreStoreInfo result=baseMapper.selectOne(queryWrapper);
		if (result!=null){
			R.failed("新增失败！商户门店已创建！");
		}
		coreStoreInfo.setStoreId(sequence.nextNo());
		coreStoreInfo.setCreatedTime(LocalDateTime.now());
		coreStoreInfo.setUpdatedTime(LocalDateTime.now());
		coreStoreInfo.setDeletedFlag("0");
		coreStoreInfo.setStatus("00");
		if (!this.save(coreStoreInfo)){
			R.failed("门店创建失败！");
		}
		return R.ok("门店创建成功！");
	}

	@Override
	public R<String> updateInfo(CoreStoreInfo coreStoreInfo) {
		coreStoreInfo.setUpdatedTime(LocalDateTime.now());
		if (!this.updateById(coreStoreInfo)){
			R.failed("门店信息修改失败！");
		}
		return R.ok("门店信息修改成功！");
	}

	@Override
	public R<String> deleteInfo(String id) {
		CoreStoreInfo coreStoreInfo=this.getById(id);
		coreStoreInfo.setDeletedFlag("1");
		if (!this.updateById(coreStoreInfo)){
			R.failed("门店信息删除失败！");
		}
		//2、查找静态码绑定记录、静态码数据，同步删除。（伪删除）
		log.info("查找静态码绑定记录、静态码数据，同步删除。（伪删除）");
		QueryWrapper<CoreCodeBindInfo> queryWrapperBind=new QueryWrapper<>();
		queryWrapperBind.eq("DELETED_FLAG", "0");
		queryWrapperBind.eq("STORE_ID",coreStoreInfo.getStoreId());
		CoreCodeBindInfo resultBind=coreCodeBindInfoMapper.selectOne(queryWrapperBind);
		coreCodeBindInfoMapper.updateDel(resultBind);
		coreCodeInfoMapper.updateDel(resultBind.getCodeId());
		return R.ok("门店信息删除成功！");
	}
}
