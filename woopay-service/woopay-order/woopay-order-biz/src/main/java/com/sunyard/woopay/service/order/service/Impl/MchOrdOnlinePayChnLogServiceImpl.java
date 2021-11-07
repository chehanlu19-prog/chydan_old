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
import com.sunyard.woopay.service.order.mapper.MchOrdOnlinePayChnLogMapper;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayChnLog;
import com.sunyard.woopay.service.order.service.MchOrdOnlinePayChnLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商户线上支付通道流水表
 *
 * @author pigx code generator
 * @date 2021-03-03 16:39:26
 */
@Service
public class MchOrdOnlinePayChnLogServiceImpl extends ServiceImpl<MchOrdOnlinePayChnLogMapper, MchOrdOnlinePayChnLog> implements MchOrdOnlinePayChnLogService {

	@Autowired
	private MchOrdOnlinePayChnLogMapper mchOrdOnlinePayChnLogMapper;

	@Override
	public MchOrdOnlinePayChnLog findMchOrdOnlinePayChnLogByMchOrdPayId(String bizSysId, String mchOrdId, String merchantId,String gateChnId,String chnReqPayOrdId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("mch_ord_id",mchOrdId);
		queryWrapper.eq("merchant_id",merchantId);
		queryWrapper.eq("gate_chn_id",gateChnId);
		queryWrapper.eq("chn_req_pay_ord_id",chnReqPayOrdId);
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public List<MchOrdOnlinePayChnLog> selectMchOrdOnlinePayChnLogListByPayOrdId(String payOrdId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("mch_pay_ord_id",payOrdId);
		return baseMapper.selectList(queryWrapper);
	}

	/**
	 * 查询当前支付订单号下的更新时间最新线上渠道支付订单
	 * @param bizSysId
	 * @param chnReqPayOrdId
	 * @param gateChnId
	 * @return
	 */
	@Override
	public List<MchOrdOnlinePayChnLog> findNewMchOrdOnlinePayChnLogsByChnReqPayOrdId(String bizSysId, String chnReqPayOrdId,String gateChnId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		if(StringUtils.isNotEmpty(gateChnId)){
			queryWrapper.eq("biz_sys_id",bizSysId);
		}
		queryWrapper.eq("chn_req_pay_ord_id",chnReqPayOrdId);
		if(StringUtils.isNotEmpty(gateChnId)){
			queryWrapper.eq("gate_chn_id",gateChnId);
		}
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public Boolean updateMchOrdOnlinePayChnLogs(List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList) {
		int result = 0;
		for(MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog : mchOrdOnlinePayChnLogList){
			result += baseMapper.updateById(mchOrdOnlinePayChnLog);
		}
		if(result == mchOrdOnlinePayChnLogList.size()){
			return true;
		}else{
			return false;
		}
	}
}
