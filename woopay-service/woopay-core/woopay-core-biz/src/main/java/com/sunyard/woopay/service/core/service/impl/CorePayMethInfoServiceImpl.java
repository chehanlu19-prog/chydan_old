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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CorePayMethInfo;
import com.sunyard.woopay.data.mapper.CorePayMethInfoMapper;
import com.sunyard.woopay.service.core.service.CorePayMethInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 支付方式
 *
 * @author pigx code generator
 * @date 2021-11-19 15:26:50
 */
@Service
public class CorePayMethInfoServiceImpl extends ServiceImpl<CorePayMethInfoMapper, CorePayMethInfo> implements CorePayMethInfoService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public R<String> saveInfo(CorePayMethInfo corePayMethInfo) {
		QueryWrapper<CorePayMethInfo> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("PAY_METH_NAME", corePayMethInfo.getPayMethName());
		queryWrapper.eq("DELETED_FLAG", "0");
		int selectCount = baseMapper.selectCount(queryWrapper);
		if (selectCount > 0) {
			return R.failed("支付方式名称已存在，不允许重复");
		}

//		corePayMethInfo.setPayMethId(sequence.nextNo());
		corePayMethInfo.setDeletedFlag("0");
		corePayMethInfo.setCreatedTime(LocalDateTime.now());
		boolean result = SqlHelper.retBool(baseMapper.insert(corePayMethInfo));
		if (result) {
			return R.ok("新增成功");
		}
		return R.failed("");
	}

	@Override
	public Boolean updateInfo(CorePayMethInfo corePayMethInfo) {
		corePayMethInfo.setUpdatedTime(LocalDateTime.now());
		return SqlHelper.retBool(baseMapper.updateById(corePayMethInfo));
	}

	@Override
	public Boolean deleteInfo(String id) {
		CorePayMethInfo corePayMethInfo=new CorePayMethInfo();
		corePayMethInfo.setPayMethId(id);
		corePayMethInfo.setDeletedFlag("1");
		return  SqlHelper.retBool(baseMapper.updateById(corePayMethInfo));
	}

	@Override
	public Boolean checkName(CorePayMethInfo corePayMethInfo) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq("DELETED_FLAG", "0");
		queryWrapper.eq("PAY_METH_NAME",corePayMethInfo.getPayMethName());
		return SqlHelper.retBool(baseMapper.selectCount(queryWrapper));
	}

	@Override
	public List<CorePayMethInfo> selectDic() {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq("DELETED_FLAG", "0");
		return baseMapper.selectList(queryWrapper);
	}
}
