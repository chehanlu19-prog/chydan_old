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
package com.sunyard.woopay.credit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.entity.CrUserCreditInfo;
import com.sunyard.woopay.credit.mapper.CrUserCreditInfoMapper;
import com.sunyard.woopay.credit.service.CrUserCreditInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户授信信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:07
 */
@Service
public class CrUserCreditInfoServiceImpl extends ServiceImpl<CrUserCreditInfoMapper, CrUserCreditInfo> implements CrUserCreditInfoService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public CrUserCreditInfo queryUserCrInfo(String type, String userId) {
		QueryWrapper queryWrapper = new QueryWrapper<>();
		queryWrapper.in("type",type);
		queryWrapper.in("deleted_flag","N");
		if(type.equals("C")){
			queryWrapper.in("customer_id",userId);
		}else{
			queryWrapper.in("merchant_id",userId);
		}
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public Boolean saveInfo(CrUserCreditInfo crUserCreditInfo) {
		// 生成主键
		String id = sequence.nextNo();
		crUserCreditInfo.setUserCreditId(id);
		java.time.LocalDateTime currentTime = LocalDateTime.now();
		crUserCreditInfo.setStatus("00");//正常
		crUserCreditInfo.setDeletedFlag("N");//未删除标记
		crUserCreditInfo.setUpdatedTime(currentTime);
		crUserCreditInfo.setCreatedTime(currentTime);

		return super.save(crUserCreditInfo);
	}

}
