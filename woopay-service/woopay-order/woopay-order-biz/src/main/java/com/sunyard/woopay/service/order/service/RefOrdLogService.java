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
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.exchange.dto.OrderRefundReqDto;
import com.sunyard.woopay.exchange.dto.OrderRefundRespDto;
import com.sunyard.woopay.service.order.po.RefOrdLog;

import java.util.List;

/**
 * 订单退款主表流水
 *
 * @author pigx code generator
 * @date 2021-03-09 14:32:26
 */
public interface RefOrdLogService extends IService<RefOrdLog> {

    List<RefOrdLog> selectRefOrdLogs(String bizSysId, String bizUsrId,String mchOrdId, String orgPayOrdId,String status);

	RefOrdLog selectRefOrdLog(String bizSysId, String sellerId, String reqRefOrdId, String refOrdId);

    ApiRespDto<OrderRefundRespDto> orderRefundOrd(ApiReqDto<OrderRefundReqDto> apiReqDto);

	RefOrdLog selectRefundLogByReqRef(String bizSysId, String reqRefOrdId, String bizUsrId);

	RefOrdLog selectRefOrdLogByRefOrdId(String refOrdId);

    boolean insert(RefOrdLog refOrdLog);

	List<RefOrdLog> queryRefOrdersByStatus(String txnStatus, String acctStatus);

	List<RefOrdLog> queryRefOrdersByAcctStatus(String acctStatus);

	int countRefundOrder(String bizSysId, String merchantId, String txnDate);

	List<RefOrdLog> pageQueryRefundOrder(int pageSize, int startIndex, String bizSysId, String merchantId, String txnDate);
}
