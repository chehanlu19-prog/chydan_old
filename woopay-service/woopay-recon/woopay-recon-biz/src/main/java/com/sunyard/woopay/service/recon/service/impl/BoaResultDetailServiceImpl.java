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
package com.sunyard.woopay.service.recon.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaResultDetail;
import com.sunyard.woopay.service.recon.entity.ErrorReconciliationStatistics;
import com.sunyard.woopay.service.recon.mapper.BoaResultDetailMapper;
import com.sunyard.woopay.service.recon.service.BoaResultDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 对账结果明细表
 *
 * @author daoq.c
 * @date 2021-05-20 16:06:58
 */
@Service
public class BoaResultDetailServiceImpl extends ServiceImpl<BoaResultDetailMapper, BoaResultDetail> implements BoaResultDetailService {

	@Autowired
	private BoaResultDetailMapper boaResultDetailMapper;

	@Override
	public ErrorReconciliationStatistics statisticsBoaResult(String eventId, String boaId, String boaDate) {
		return boaResultDetailMapper.statisticsBoaResult(eventId,boaId,boaDate);
	}

	@Override
	public Page<BoaResultDetail> pageList(Page page, BoaResultDetail boaResultDetail) {
		return baseMapper.pageList(page,boaResultDetail);
	}

	@Override
	public List<BoaResultDetail> pageBoaResultDetail(int pageSize, int startIndex, String orderType, BoaBillTask boaBillTask) {
		return boaResultDetailMapper.pageBoaResultDetail(pageSize, startIndex,
				boaBillTask.getEventId(), boaBillTask.getId(), boaBillTask.getBoaDate(), orderType);
	}
}
