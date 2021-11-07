package com.sunyard.woopay.service.account.handler;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.entity.*;

import java.math.BigDecimal;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/6 0006 17:56
 * @Description: 退款下账
 */
public interface RefundAcctHandler {

    /**
     * 创建退款流水
     * @param vAcctRefundLog
     * @param vAcctRefundRechargeLog
     */
    void precreateRefund(VAcctRefundLog vAcctRefundLog, VAcctRefundRechargeLog vAcctRefundRechargeLog);

    /**
     * 创建退款流水
     * @param vAcctRefundLog
     * @param vAcctRefundConsumeLog
     */
    void precreateRefund(VAcctRefundLog vAcctRefundLog, VAcctRefundConsumeLog vAcctRefundConsumeLog);

    /**
     * 异步退款下账（即时到账）
     * @param vAcctRefundLog
     * @param vAcctRefundRechargeLog
     * @param vAcctLog
     * @param vAcctRechargeLog
     */
    void refundHandlerAsync(VAcctRefundLog vAcctRefundLog, VAcctRefundRechargeLog vAcctRefundRechargeLog, VAcctLog vAcctLog, VAcctRechargeLog vAcctRechargeLog);

    /**
     * 异步退款下账（担保支付）
     * @param vAcctRefundLog
     * @param vAcctRefundConsumeLog
     * @param vAcctLog
     * @param vAcctConsumeLog
     */
    void refundHandlerAsync(VAcctRefundLog vAcctRefundLog, VAcctRefundConsumeLog vAcctRefundConsumeLog, VAcctLog vAcctLog, VAcctConsumeLog vAcctConsumeLog);

    /**
     * 更新支付充值退款
     * @param vAcctRefundLog
     * @param vAcctRefundRechargeLog
     * @param vAcctRechargeLog
     */
    void updateRechargeRefund(VAcctRefundLog vAcctRefundLog, VAcctRefundRechargeLog vAcctRefundRechargeLog, VAcctRechargeLog vAcctRechargeLog);

    /**
     * 更新担保下单退款
     * @param vAcctRefundLog
     * @param vAcctRefundConsumeLog
     * @param vAcctConsumeLog
     */
    void updateConsumeRefund(VAcctRefundLog vAcctRefundLog, VAcctRefundConsumeLog vAcctRefundConsumeLog, VAcctConsumeLog vAcctConsumeLog);

    /**
     * 查询退款下账结果
     * @param refundId
     * @param backRefundId
     * @return
     */
    ResponseDto queryRefundResult(String refundId, String backRefundId);


    ResponseDto refundHandler(String refundId, String oriRefBackId, BigDecimal amount);

    void handlerRefundConsumeResult(VAcctRefundLog vAcctRefundLog, VAcctRefundConsumeLog vAcctRefundConsumeLog, VAcctConsumeLog vAcctConsumeLog, ResponseDto responseDto);

    void handlerRefundRechargeResult(VAcctRefundLog vAcctRefundLog, VAcctRefundRechargeLog vAcctRefundRechargeLog, VAcctRechargeLog vAcctRechargeLog, ResponseDto responseDto);
}
