package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedDepositsProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedDepositsQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.DepositsProvideReqDto;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/7 0007 13:55
 * @Description: 支付充值
 */
public interface DepositsService {

    /**
     * 支付充值
     * @param reqDto
     * @return
     */
    ResponseDto create(DepositsProvideReqDto reqDto);

    /**
     * 合并支付充值
     * @return
     */
    ResponseDto combinedCreate(CombinedDepositsProvideReqDto reqDto);

    /**
     * 合并支付充值查询
     * @return
     */
    ResponseDto combinedQuery(CombinedDepositsQueryProvideReqDto reqDto);
}
