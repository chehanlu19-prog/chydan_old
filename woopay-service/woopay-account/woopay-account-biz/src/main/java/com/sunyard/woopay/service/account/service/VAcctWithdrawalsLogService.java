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

package com.sunyard.woopay.service.account.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.account.entity.VAcctWithdrawalsLog;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;
import com.sunyard.woopay.service.account.entity.WithdrawalsReport;

import java.util.List;

/**
 * 提现流水表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:05
 */
public interface VAcctWithdrawalsLogService extends IService<VAcctWithdrawalsLog> {

    /**
     * 新增
     * @param vAcctWithdrawalsLog
     */
    void record(VAcctWithdrawalsLog vAcctWithdrawalsLog);

    /**
     * 更新
     * @param vAcctWithdrawalsLog
     */
    void update(VAcctWithdrawalsLog vAcctWithdrawalsLog, VBalanceAcctInfo vBalanceAcctInfo);

	/**
	 * 提现交易统计
	 * @param date
	 * @return
	 */
	List<WithdrawalsReport> withdrawalStatistic(String date);

	/**
	 * 统计提现流水总数
	 * @return
	 */
	int countWithdrawalsLog();

	/**
	 * 分页查询提现流水记录
	 * @param pageSize
	 * @param start
	 * @return
	 */
	List<VAcctWithdrawalsLog> pageQueryWithdrawalsLog(int pageSize, int start);

}
