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
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.order.mapper.MchOrdOnlinePayLogMapper;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.service.MchOrdOnlinePayLogService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商户线上支付流水表
 *
 * @author hwx
 * @date 2021-01-28 10:27:53
 */
@Service
public class MchOrdOnlinePayLogServiceImpl extends ServiceImpl<MchOrdOnlinePayLogMapper, MchOrdOnlinePayLog> implements MchOrdOnlinePayLogService {

	@Override
	public MchOrdOnlinePayLog findMchOnlineByMchOrdId(String bizSysId, String mchOrdId, String merchantId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("mch_ord_id",mchOrdId);
		queryWrapper.eq("merchant_id",merchantId);
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public int insert(MchOrdOnlinePayLog mchOrdOnlinePayLog) {
		return baseMapper.insert(mchOrdOnlinePayLog);
	}

	@Override
	public MchOrdOnlinePayLog selectMchOrdOnlinePayLog(String bizSysId, String mchPayOrdId, String sellerId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("mch_pay_ord_id",mchPayOrdId);
		queryWrapper.eq("merchant_id",sellerId);
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public MchOrdOnlinePayLog selectMchOrdOnlinePayLogByReqOrPay(String bizSysId, String sellerId, String mchOrdId, String mchPayOrdId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("merchant_id",sellerId);
		if(StringUtils.isNotEmpty(mchOrdId)){
			queryWrapper.eq("mch_ord_id",mchOrdId);
		}else{
			queryWrapper.eq("mch_pay_ord_id",mchPayOrdId);
		}
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public List<MchOrdOnlinePayLog> selectMchOrdOnlinePayLogListByPayOrdId(String payOrdId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("mch_pay_ord_id",payOrdId);
		return baseMapper.selectList(queryWrapper);
	}
}
