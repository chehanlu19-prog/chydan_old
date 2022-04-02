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
import com.sunyard.woopay.credit.dto.req.SubscribeQueryReqDto;
import com.sunyard.woopay.credit.entity.CrSubscribeRegInfo;
import com.sunyard.woopay.credit.mapper.CrSubscribeRegInfoMapper;
import com.sunyard.woopay.credit.service.CrSubscribeRegInfoService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 订阅信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:07
 */
@Service
public class CrSubscribeRegInfoServiceImpl extends ServiceImpl<CrSubscribeRegInfoMapper, CrSubscribeRegInfo> implements CrSubscribeRegInfoService {

	@Override
	public CrSubscribeRegInfo query(CrSubscribeRegInfo crSubscribeRegInfo) {
		QueryWrapper queryWrapper = new QueryWrapper();
		if(null != crSubscribeRegInfo.getSubscribeType()){
			queryWrapper.eq("subscribe_type",crSubscribeRegInfo.getSubscribeType());
		}
		if(null != crSubscribeRegInfo.getCustomerId()){
			queryWrapper.eq("customer_id",crSubscribeRegInfo.getCustomerId());
		}
		if(null != crSubscribeRegInfo.getAppid()){
			queryWrapper.eq("appid",crSubscribeRegInfo.getAppid());
		}
		if(null != crSubscribeRegInfo.getOpenid()){
			queryWrapper.eq("openid",crSubscribeRegInfo.getOpenid());
		}
		if(null != crSubscribeRegInfo.getTemplateId()){
			queryWrapper.eq("template_id",crSubscribeRegInfo.getTemplateId());
		}
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public List<CrSubscribeRegInfo> subscribeQuery(SubscribeQueryReqDto reqDto) {
		//查询订阅信息
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("customer_id",reqDto.getCustomerId());
		queryWrapper.eq("appid",reqDto.getAppId());
		return baseMapper.selectList(queryWrapper);
	}
}
