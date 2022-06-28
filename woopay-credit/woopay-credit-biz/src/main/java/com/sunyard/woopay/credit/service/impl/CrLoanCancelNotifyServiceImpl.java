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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.dto.req.LoanCancelNotifyReqDto;
import com.sunyard.woopay.credit.entity.CrLoanCancelNotify;
import com.sunyard.woopay.credit.mapper.CrLoanCancelNotifyMapper;
import com.sunyard.woopay.credit.service.CrLoanCancelNotifyService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 资方放款取消通知表
 *
 * @author pigx code generator
 * @date 2022-05-30 17:14:31
 */
@Service
public class CrLoanCancelNotifyServiceImpl extends ServiceImpl<CrLoanCancelNotifyMapper, CrLoanCancelNotify> implements CrLoanCancelNotifyService {

	@Override
	public Page<CrLoanCancelNotify> queryPage(Page page, LoanCancelNotifyReqDto reqDto) {

		LambdaQueryWrapper<CrLoanCancelNotify> wrapper = new LambdaQueryWrapper<>();
		wrapper.eq(StringUtils.isNotEmpty(reqDto.getFunderId()),CrLoanCancelNotify::getFunderId,reqDto.getFunderId())
				.like(StringUtils.isNotEmpty(reqDto.getCustomerId()),CrLoanCancelNotify::getCustomerId,reqDto.getCustomerId())
				.like(StringUtils.isNotEmpty(reqDto.getOrderId()),CrLoanCancelNotify::getOrderId,reqDto.getOrderId());
		if (reqDto.getStartDate() != null){
			wrapper.ge(StringUtils.isNotEmpty(String.valueOf(reqDto.getStartDate())),CrLoanCancelNotify::getChangedTime, LocalDateTime.of(reqDto.getStartDate(), LocalTime.MIN));
		}
		if (reqDto.getEndDate() != null){
			wrapper.le(StringUtils.isNotEmpty(String.valueOf(reqDto.getEndDate())),CrLoanCancelNotify::getChangedTime,LocalDateTime.of(reqDto.getEndDate(),LocalTime.MAX));
		}

		return baseMapper.selectPage(page,wrapper);
	}
}
