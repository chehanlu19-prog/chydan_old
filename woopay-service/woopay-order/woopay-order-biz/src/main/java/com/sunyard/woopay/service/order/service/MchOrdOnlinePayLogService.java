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
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;

import java.util.List;

/**
 * 商户线上支付流水表
 *
 * @author hwx
 * @date 2021-01-28 10:27:53
 */
public interface MchOrdOnlinePayLogService extends IService<MchOrdOnlinePayLog> {


	MchOrdOnlinePayLog findMchOnlineByMchOrdId(String bizSysId, String mchOrdId, String merchantId);

    int insert(MchOrdOnlinePayLog mchOrdOnlinePayLog);

	MchOrdOnlinePayLog selectMchOrdOnlinePayLog(String bizSysId, String mchPayOrdId, String sellerId);

	MchOrdOnlinePayLog selectMchOrdOnlinePayLogByReqOrPay(String bizSysId, String sellerId, String mchOrdId, String mchPayOrdId);

	List<MchOrdOnlinePayLog> selectMchOrdOnlinePayLogListByPayOrdId(String payOrdId);
}
