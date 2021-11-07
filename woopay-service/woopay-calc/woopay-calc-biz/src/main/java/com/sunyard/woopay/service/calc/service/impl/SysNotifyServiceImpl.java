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
import com.sunyard.woopay.service.calc.entity.SysNotify;
import com.sunyard.woopay.service.calc.mapper.SysNotifyMapper;
import com.sunyard.woopay.service.calc.service.SysNotifyService;
import org.springframework.stereotype.Service;

/**
 * 
 *
 * @author pigx code generator
 * @date 2021-04-27 15:47:38
 */
@Service
public class SysNotifyServiceImpl extends ServiceImpl<SysNotifyMapper, SysNotify> implements SysNotifyService {


    @Override
    public SysNotify findOne(String bizSysId,String notifyType) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("notify_type",notifyType);
        return baseMapper.selectOne(queryWrapper);
    }


	@Override
	public String selectNotifyUrlByBizAndType(String bizSysId, String notifyType) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("notify_type",notifyType);
		return (baseMapper.selectOne(queryWrapper)==null?null:baseMapper.selectOne(queryWrapper).getNotifyUrl());
	}



}
