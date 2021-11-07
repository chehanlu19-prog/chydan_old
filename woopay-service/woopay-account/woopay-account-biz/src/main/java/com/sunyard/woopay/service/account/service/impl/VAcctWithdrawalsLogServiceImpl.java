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
package com.sunyard.woopay.service.account.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.account.entity.VAcctWithdrawalsLog;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;
import com.sunyard.woopay.service.account.entity.WithdrawalsReport;
import com.sunyard.woopay.service.account.mapper.VAcctWithdrawalsLogMapper;
import com.sunyard.woopay.service.account.service.VAcctWithdrawalsLogService;
import com.sunyard.woopay.service.account.service.VBalanceAcctInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 提现流水表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:05
 */
@Service
public class VAcctWithdrawalsLogServiceImpl extends ServiceImpl<VAcctWithdrawalsLogMapper, VAcctWithdrawalsLog> implements VAcctWithdrawalsLogService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private VAcctWithdrawalsLogMapper vAcctWithdrawalsLogMapper;

	@Autowired
	private VBalanceAcctInfoService vBalanceAcctInfoService;

    @Override
    public void record(VAcctWithdrawalsLog vAcctWithdrawalsLog) {
        vAcctWithdrawalsLog.setQueryFlag("0");
        vAcctWithdrawalsLog.setNotifyFlag("0");
        vAcctWithdrawalsLog.setStatus(AcctStatusEnum.INIT.getCode());
        // 创建、修改时间
        LocalDateTime currentTime = LocalDateTime.now();
        vAcctWithdrawalsLog.setCreatedTime(currentTime);
        vAcctWithdrawalsLog.setUpdatedTime(currentTime);
        vAcctWithdrawalsLog.setTxnDate(DateUtils.getDate());
        super.save(vAcctWithdrawalsLog);
    }

    @Override
	@Transactional(rollbackFor = Exception.class)
    public void update(VAcctWithdrawalsLog vAcctWithdrawalsLog, VBalanceAcctInfo vBalanceAcctInfo) {
        LocalDateTime currentTime = LocalDateTime.now();
        vAcctWithdrawalsLog.setUpdatedTime(currentTime);
		vAcctWithdrawalsLog.setTxnDate(DateUtils.getDate());
        super.updateById(vAcctWithdrawalsLog);
        // 更新提现商户电子账簿余额
		/*BigDecimal settledAmount = vBalanceAcctInfo.getSettledAmount();
		vBalanceAcctInfo.setSettledAmount(settledAmount.subtract(vAcctWithdrawalsLog.getAmount()));
		vBalanceAcctInfoMapper.updateById(vBalanceAcctInfo);*/
		vBalanceAcctInfo.setUpdatedTime(currentTime);
		vBalanceAcctInfoService.updateWithdrawalsAmount(vBalanceAcctInfo);
    }

	@Override
	public List<WithdrawalsReport> withdrawalStatistic(String date) {
		List<Map<String,Object>> objList = vAcctWithdrawalsLogMapper.selectWithdrawalStatisticByDate(date);
		List <WithdrawalsReport> withdrawalsReportList = new ArrayList<>();
		for(Object object : objList){
			WithdrawalsReport withdrawalsReport = ConvertUtils.convertData(object, WithdrawalsReport.class);
			withdrawalsReport = pageWithdrawalsReport(withdrawalsReport,date);
			withdrawalsReportList.add(withdrawalsReport);
		}
		return withdrawalsReportList;
	}

	private WithdrawalsReport pageWithdrawalsReport(WithdrawalsReport withdrawalsReport,String date) {
    	withdrawalsReport.setId(sequence.nextNo());
    	withdrawalsReport.setWithdrawalDate(date);
    	withdrawalsReport.setStatisticsTime(LocalDateTime.now());
    	return withdrawalsReport;
	}

	@Override
	public int countWithdrawalsLog() {
		return vAcctWithdrawalsLogMapper.countWithdrawalsLog();
	}

	@Override
	public List<VAcctWithdrawalsLog> pageQueryWithdrawalsLog(int pageSize, int start) {
		return vAcctWithdrawalsLogMapper.pageQueryWithdrawalsLog(pageSize, start);
	}
}
