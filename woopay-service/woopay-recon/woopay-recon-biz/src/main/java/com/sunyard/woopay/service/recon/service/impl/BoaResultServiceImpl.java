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
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.recon.dto.BoaResultDto;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaResult;
import com.sunyard.woopay.service.recon.mapper.BoaResultDetailMapper;
import com.sunyard.woopay.service.recon.mapper.BoaResultMapper;
import com.sunyard.woopay.service.recon.service.BoaResultService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 对账结果汇总表
 *
 * @author daoq.c
 * @date 2021-05-20 16:06:58
 */
@Slf4j
@Service
public class BoaResultServiceImpl extends ServiceImpl<BoaResultMapper, BoaResult> implements BoaResultService {

    @Override
    public Page<BoaResult> pageList(Page page, BoaResultDto resultDto) {
        return baseMapper.pageList(page,resultDto);
    }
	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private BoaResultDetailMapper boaResultDetailMapper;

	@Override
	public void countBoaResult(BoaBillTask boaBillTask) {
		log.info("汇总统计对账结果");
		Map<String,Object> result = boaResultDetailMapper
				.countBoaResult(boaBillTask.getEventId(), boaBillTask.getId(), boaBillTask.getBoaDate());
		if(result == null){
			throw new RuntimeException("对账结果统计失败");
		}
		// 获取结果数据
		String paySumAmt = result.get("pay_sum_amt") == null ? "0" : result.get("pay_sum_amt").toString();
		BigDecimal payTotalAmount = new BigDecimal(paySumAmt);
		Integer payTotalCount = Integer.valueOf(result.get("pay_sum_cnt").toString());
		String refSumAmt = result.get("ref_sum_amt") == null ? "0" : result.get("ref_sum_amt").toString();
		BigDecimal refundTotalAmount = new BigDecimal(refSumAmt);
		Integer refundTotalCount = Integer.valueOf(result.get("ref_sum_cnt").toString());

		BoaResult boaResult = new BoaResult();
		BeanUtils.copyProperties(boaBillTask, boaResult);
		boaResult.setId(sequence.nextNo());
		boaResult.setProcessId(boaBillTask.getId());
		boaResult.setPayTotalAmount(payTotalAmount);
		boaResult.setPayTotalCount(payTotalCount);
		boaResult.setRefundTotalAmount(refundTotalAmount);
		boaResult.setRefundTotalCount(refundTotalCount);
		LocalDateTime currentTime = LocalDateTime.now();
		boaResult.setCreatedTime(currentTime);
		boaResult.setUpdatedTime(currentTime);
		baseMapper.insert(boaResult);
	}
}
