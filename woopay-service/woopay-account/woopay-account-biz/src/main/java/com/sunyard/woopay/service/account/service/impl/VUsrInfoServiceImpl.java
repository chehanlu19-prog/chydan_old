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
package com.sunyard.woopay.service.account.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.account.entity.VUsrInfo;
import com.sunyard.woopay.service.account.mapper.VUsrInfoMapper;
import com.sunyard.woopay.service.account.service.VUsrInfoService;
import org.springframework.stereotype.Service;

/**
 * 业务用户信息表
 *
 * @author pigx code generator
 * @date 2021-03-18 14:24:12
 */
@Service
public class VUsrInfoServiceImpl extends ServiceImpl<VUsrInfoMapper, VUsrInfo> implements VUsrInfoService {

	@Override
	public VUsrInfo queryUserInfo(String bizUsrId, String usrType) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_usr_id",bizUsrId);
		queryWrapper.eq("usr_type",usrType);
		return baseMapper.selectOne(queryWrapper);
	}
}
