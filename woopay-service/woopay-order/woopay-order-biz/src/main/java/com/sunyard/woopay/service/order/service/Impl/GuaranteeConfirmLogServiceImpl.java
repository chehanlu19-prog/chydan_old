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
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.order.mapper.GuaranteeConfirmLogMapper;
import com.sunyard.woopay.service.order.po.GuaranteeConfirmLog;
import com.sunyard.woopay.service.order.service.GuaranteeConfirmLogService;
import org.springframework.stereotype.Service;

/**
 * 担保交易确认流水表
 *
 * @author diao.w
 * @date 2021-04-30 11:21:11
 */
@Service
public class GuaranteeConfirmLogServiceImpl extends ServiceImpl<GuaranteeConfirmLogMapper, GuaranteeConfirmLog> implements GuaranteeConfirmLogService {

	@Override
	public ResponseDto<GuaranteeConfirmLog> selectGuaranteeLogByReq(String reqConfirmId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("req_confirm_id",reqConfirmId);
		return ResponseDto.successResp(baseMapper.selectOne(queryWrapper));
	}

	@Override
	public boolean saveGuaranteeConfirmLog(GuaranteeConfirmLog guaranteeConfirmLog) {
		return baseMapper.insert(guaranteeConfirmLog)==1;
	}
}
