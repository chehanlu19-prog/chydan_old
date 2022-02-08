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
import com.sunyard.woopay.data.entity.AcctLogTrade;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.service.account.dto.req.CountOutPendAmtReqDto;
import com.sunyard.woopay.service.account.dto.resp.CountOutPendAmtRespDto;

import java.util.List;

/**
 * 账户流水表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
public interface AcctLogTradeService extends IService<AcctLogTrade> {

    /**
     * 新增
     * @param acctLogTrade
     * @return
     */
    Boolean insert(AcctLogTrade acctLogTrade);

    /**
     * 批量新增
     * @param acctLogTradeList
     * @return
     */
    Boolean insertBatch(List<AcctLogTrade> acctLogTradeList);

    /**
     * 根据订单号，查询记账流水
     * @param orderId
     * @return
     */
    AcctLogTrade findByOrderId(String orderId);

    /**
     * 统计账户记账日在途账簿，退款出金
     * @param blngSrcId
     * @param blngSrcTp
     * @param galleryId
     * @param acctDate
     * @return
     */
    CollectionPo countOutPendAmt(String blngSrcId, String blngSrcTp, String galleryId, String acctDate);

    /**
     * 查询记账流水
     * @param bookNo
     * @param trxScenes
     * @param orderId
     * @return
     */
    AcctLogTrade findByCondition(String bookNo, String trxScenes, String orderId);
}
