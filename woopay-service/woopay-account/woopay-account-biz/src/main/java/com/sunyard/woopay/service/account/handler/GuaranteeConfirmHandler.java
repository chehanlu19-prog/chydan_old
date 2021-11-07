package com.sunyard.woopay.service.account.handler;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.entity.VAcctConsumeLog;
import com.sunyard.woopay.service.account.entity.VGuaranteeConfirmLog;
import org.springframework.stereotype.Service;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/17 0017 16:22
 * @Description: 担保确认
 */
@Service
public interface GuaranteeConfirmHandler {

    /**
     * 合并支付担保确认
     * @param vGuaranteeConfirmLog
     * @param vAcctConsumeLog
     * @return
     */
    ResponseDto sendConfirmRequest(VGuaranteeConfirmLog vGuaranteeConfirmLog, VAcctConsumeLog vAcctConsumeLog);

    /**
     * 确认成功，更新流水
     * @param vGuaranteeConfirmLog
     * @param vAcctConsumeLog
     */
    void dealConfirmSuccess(VAcctConsumeLog vAcctConsumeLog, VGuaranteeConfirmLog vGuaranteeConfirmLog);

    /**
     * 合并支付担保确认结果查询
     * @param vGuaranteeConfirmLog
     * @return
     */
    ResponseDto queryConfirmResult(VGuaranteeConfirmLog vGuaranteeConfirmLog);
}
