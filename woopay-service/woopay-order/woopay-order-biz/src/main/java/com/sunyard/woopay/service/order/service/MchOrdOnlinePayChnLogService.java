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
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayChnLog;

import java.util.List;


/**
 * 商户线上支付通道流水表
 *
 * @author pigx code generator
 * @date 2021-03-03 16:39:26
 */
public interface MchOrdOnlinePayChnLogService extends IService<MchOrdOnlinePayChnLog> {

    MchOrdOnlinePayChnLog findMchOrdOnlinePayChnLogByMchOrdPayId(String bizSysId, String mchOrdId, String merchantId,String gateChnId,String chnReqPayOrdId);

    List<MchOrdOnlinePayChnLog> selectMchOrdOnlinePayChnLogListByPayOrdId(String payOrdId);

	List<MchOrdOnlinePayChnLog> findNewMchOrdOnlinePayChnLogsByChnReqPayOrdId(String bizSysId, String chnReqPayOrdId,String gateChnId);

	Boolean updateMchOrdOnlinePayChnLogs(List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList);
}
