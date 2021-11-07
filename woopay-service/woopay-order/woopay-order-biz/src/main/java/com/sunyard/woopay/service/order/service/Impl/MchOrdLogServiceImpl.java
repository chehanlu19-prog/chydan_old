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
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.order.mapper.MchOrdLogMapper;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.TradeStatistics;
import com.sunyard.woopay.service.order.service.MchOrdLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 商户订单流水表
 *
 * @author hwx
 * @date 2021-01-28 10:29:06
 */
@Service
public class MchOrdLogServiceImpl extends ServiceImpl<MchOrdLogMapper, MchOrdLog> implements MchOrdLogService {

    @Autowired
	private MchOrdLogMapper mchOrdLogMapper;

	@Override
    public List<MchOrdLog> selectByTab(String masterOrdId) {
    	QueryWrapper queryWrapper = new QueryWrapper();
    	queryWrapper.eq("master_ord_id",masterOrdId);
        return baseMapper.selectList(queryWrapper);
    }

	@Override
	public List<MchOrdLog> findMchOrdByMasterOrdId(String bizSysId, String masterOrdId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("master_ord_id",masterOrdId);
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public int insert(MchOrdLog mchOrdLog) {
		return baseMapper.insert(mchOrdLog);
	}

	@Override
	public int insertMchOrdLogList(List<MchOrdLog> mchOrdLogs) {
		return baseMapper.insertBatchSomeColumn(mchOrdLogs);
	}

	@Override
	public List<MchOrdLog> selectByTabList(MchOrdLog mchOrdLog) {
		return baseMapper.selectByTabList(mchOrdLog);
	}



	@Override
	public MchOrdLog selectMchOrdLog(String bizSysId, String mchOrdId, String sellerId) {
    	QueryWrapper queryWrapper = new QueryWrapper();
    	queryWrapper.eq("biz_sys_id",bizSysId);
    	queryWrapper.eq("merchant_id",sellerId);
		queryWrapper.eq("mch_ord_id",mchOrdId);
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public int update(MchOrdLog mchOrdLog) {
		return baseMapper.updateById(mchOrdLog);
	}

	@Override
	public List<MchOrdLog> selectMchOrdList(String bizSysId, String payOrdId) {
    	QueryWrapper queryWrapper = new QueryWrapper();
    	queryWrapper.eq("biz_sys_id",bizSysId);
    	queryWrapper.eq("master_ord_id",payOrdId);
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public List<TradeStatistics> selectTradeStatisticsByDate(String lastDay) {
		List<Map<String,Object>> objList = mchOrdLogMapper.selectTradeStatisticsByDate(lastDay);
		List <TradeStatistics> tradeStatisticsList = new ArrayList<>();
		for(Object object : objList){
			TradeStatistics tradeStatistics = ConvertUtils.convertData(object, TradeStatistics.class);
			tradeStatisticsList.add(tradeStatistics);
		}
		return tradeStatisticsList;
	}

	@Override
	public String selectMchOrdLogGateChnIdByMasterOrdId(String bizSysId, String mchPayOrdId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("biz_sys_id",bizSysId);
		queryWrapper.eq("master_ord_id",mchPayOrdId);
		List<MchOrdLog> mchOrdLogList = baseMapper.selectList(queryWrapper);
		String gateChnId = null;
		if(mchOrdLogList == null || mchOrdLogList.size() == 0){
			return null;
		}
		for(MchOrdLog mchOrdLog : mchOrdLogList){
			if(StringUtils.isNotEmpty(mchOrdLog.getGateChnId())){
				gateChnId = mchOrdLog.getGateChnId();
				break;
			}
		}
		return gateChnId;
	}

	@Override
	public int updateMchOrderSendMessageFlag(MchOrdLog mchOrdLog) {
		MchOrdLog mchOrdLog0 = baseMapper.selectById(mchOrdLog.getId());
		mchOrdLog0.setIsNotify(mchOrdLog.getIsNotify());
		return baseMapper.updateById(mchOrdLog0);
	}

	@Override
	public List<String> queryMerchants(String bizSysId, String txnDate) {
		return baseMapper.queryMerchants(bizSysId, txnDate);
	}

	@Override
	public int countPayOrder(String bizSysId, String merchantId, String txnDate) {
		return baseMapper.countPayOrder(bizSysId, merchantId, txnDate);
	}

	@Override
	public List<MchOrdLog> pageQueryPayOrder(int pageSize, int startIndex, String bizSysId, String merchantId, String txnDate) {
		return baseMapper.pageQueryPayOrder(pageSize, startIndex, bizSysId, merchantId, txnDate);
	}
}
