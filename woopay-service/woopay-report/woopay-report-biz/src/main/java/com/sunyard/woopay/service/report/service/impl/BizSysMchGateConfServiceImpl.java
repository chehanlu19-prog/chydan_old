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
package com.sunyard.woopay.service.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.report.entity.BizSysMchGateConf;
import com.sunyard.woopay.service.report.mapper.BizSysMchGateConfMapper;
import com.sunyard.woopay.service.report.service.BizSysMchGateConfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 网关业务配置管理表
 *
 * @author pigx code generator
 * @date 2021-01-14 16:33:43
 */
@Service
public class BizSysMchGateConfServiceImpl extends ServiceImpl<BizSysMchGateConfMapper, BizSysMchGateConf> implements BizSysMchGateConfService {

	@Autowired
	private BizSysMchGateConfMapper bizSysMchGateConfMapper;

	@Override
	public BizSysMchGateConf getOne(String bizSysId, String gateBankId, String bizType, String appType) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("gate_bank_id",gateBankId);
		queryWrapper.eq("biz_type",bizType);
		queryWrapper.eq("app_type", appType);
		return getOne(queryWrapper);  
	}

	@Override
	public List<Map<String,String>> findBizSysAuth(String bizSysId,String bizType, String appType) {
		return bizSysMchGateConfMapper.getBizSysMchGateConf(bizSysId, bizType,appType);
	}




}
