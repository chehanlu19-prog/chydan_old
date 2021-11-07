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

package com.sunyard.woopay.service.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.TradeStatistics;

import java.util.List;

/**
 * 商户订单流水表
 *
 * @author hwx
 * @date 2021-01-28 10:29:06
 */
public interface MchOrdLogService extends IService<MchOrdLog> {
    List<MchOrdLog> selectByTab(String masterOrdId);

    List<MchOrdLog> findMchOrdByMasterOrdId(String bizSysId, String masterOrdId);

    int insert(MchOrdLog mchOrdLog);

	int insertMchOrdLogList(List<MchOrdLog> mchOrdLogs);

    List<MchOrdLog> selectByTabList(MchOrdLog mchOrdLog);

	MchOrdLog selectMchOrdLog(String bizSysId, String mchOrdId, String sellerId);

	int update(MchOrdLog mchOrdLog);

	List<MchOrdLog> selectMchOrdList(String bizSysId, String payOrdId);

	List<TradeStatistics> selectTradeStatisticsByDate(String lastDay);

    String selectMchOrdLogGateChnIdByMasterOrdId(String bizSysId, String mchPayOrdId);

	int updateMchOrderSendMessageFlag(MchOrdLog mchOrdLog);

	List<String> queryMerchants(String bizSysId, String txnDate);

	int countPayOrder(String bizSysId, String merchantId, String txnDate);

	List<MchOrdLog> pageQueryPayOrder(int pageSize, int startIndex, String bizSysId, String merchantId, String txnDate);
}
