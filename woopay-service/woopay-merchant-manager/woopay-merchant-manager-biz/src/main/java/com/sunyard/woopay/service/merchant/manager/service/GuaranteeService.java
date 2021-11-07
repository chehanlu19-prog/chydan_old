package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedGuaranteeDepositProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedGuaranteeQueryProvideReqDto;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/7 0007 13:55
 * @Description: 担保下单
 */
public interface GuaranteeService {

    /**
     * 合并支付担保下单
     * @param reqDto
     * @return
     */
    ResponseDto combinedCreate(CombinedGuaranteeDepositProvideReqDto reqDto);

    /**
     * 合并支付担保下单查询
     * @param reqDto
     * @return
     */
    ResponseDto combinedQuery(CombinedGuaranteeQueryProvideReqDto reqDto);
}
