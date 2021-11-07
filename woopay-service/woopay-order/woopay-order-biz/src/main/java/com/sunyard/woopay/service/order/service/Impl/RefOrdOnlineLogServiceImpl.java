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
package com.sunyard.woopay.service.order.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.order.mapper.RefOrdOnlineLogMapper;
import com.sunyard.woopay.service.order.po.RefOrdOnlineLog;
import com.sunyard.woopay.service.order.service.RefOrdOnlineLogService;
import org.springframework.stereotype.Service;

/**
 * 线上退款日志表
 *
 * @author pigx code generator
 * @date 2021-03-09 14:32:27
 */
@Service
public class RefOrdOnlineLogServiceImpl extends ServiceImpl<RefOrdOnlineLogMapper, RefOrdOnlineLog> implements RefOrdOnlineLogService {
	@Override
	public RefOrdOnlineLog selectRefOrdOnlineLogByRefOrdId(String refOrdId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("ref_ord_id",refOrdId);
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public boolean insert(RefOrdOnlineLog refOrdOnlineLog) {
		return baseMapper.insert(refOrdOnlineLog) == 1;
	}
}
