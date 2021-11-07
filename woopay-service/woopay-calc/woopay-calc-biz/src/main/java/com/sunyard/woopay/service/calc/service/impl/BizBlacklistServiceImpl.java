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
package com.sunyard.woopay.service.calc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.calc.entity.BizBlacklist;
import com.sunyard.woopay.service.calc.mapper.BizBlacklistMapper;
import com.sunyard.woopay.service.calc.service.BizBlacklistService;
import org.springframework.stereotype.Service;

/**
 * 黑名单管理
 *
 * @author wd
 * @date 2021-07-22 19:50:33
 */
@Service
public class BizBlacklistServiceImpl extends ServiceImpl<BizBlacklistMapper, BizBlacklist> implements BizBlacklistService {

	@Override
	public BizBlacklist selectBlacklistByBizSysIdAndBizUsrId(String bizSysId, String bizUsrId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("biz_user_id",bizUsrId);
		queryWrapper.eq("status","N");
		return baseMapper.selectOne(queryWrapper);
	}
}
