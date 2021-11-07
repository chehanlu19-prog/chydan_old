package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedDepositsConfirmProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedDepositsConfirmQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.GuaranteeConfirmProvideReqDto;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/7 0007 18:55
 * @Description: 担保确认
 */
public interface GuaranteeConfirmService {

    /**
     * 担保确认
     * @param provideReqDto
     * @return
     */
    ResponseDto guaranteeConfirm(GuaranteeConfirmProvideReqDto provideReqDto);

    /**
     * 合并支付担保确认
     * @param provideReqDto
     * @return
     */
    ResponseDto combinedGuaranteeConfirm(CombinedDepositsConfirmProvideReqDto provideReqDto);

    /**
     * 合并支付担保确认结果查询
     * @param provideReqDto
     * @return
     */
    ResponseDto combinedGuaranteeConfirmQuery(CombinedDepositsConfirmQueryProvideReqDto provideReqDto);
}
