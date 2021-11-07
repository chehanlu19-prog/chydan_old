package com.sunyard.woopay.service.account.handler;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.entity.VAcctConsumeLog;
import com.sunyard.woopay.service.account.entity.VAcctRechargeLog;
import com.sunyard.woopay.service.account.entity.VAcctRefundLog;
import com.sunyard.woopay.service.account.entity.VAcctTransferLog;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/6 0006 17:56
 * @Description: 分账
 */
public interface AllocationAcctHandler {

    /**
     * 单笔分账处理
     * @param vAcctTransferLog
     * @return
     */
    ResponseDto sendTransferRequest(VAcctTransferLog vAcctTransferLog, String passWord);

    /**
     * 更新分账结果（担保支付）
     * @param vAcctTransferLog
     * @param vAcctConsumeLog
     */
    void updateAllocationPayResult(VAcctTransferLog vAcctTransferLog, VAcctConsumeLog vAcctConsumeLog);

    /**
     * 更新分账结果（及时到账）
     * @param vAcctTransferLog
     * @param vAcctRechargeLog
     */
    void updateAllocationPayResult(VAcctTransferLog vAcctTransferLog, VAcctRechargeLog vAcctRechargeLog);

    /**
     * 更新分账结果（退款）
     * @param vAcctTransferLog
     */
    void updateAllocationRefundResult(VAcctTransferLog vAcctTransferLog, VAcctRefundLog vAcctRefundLog);

    /**
     * 查询分账结果
     * @param vAcctTransferLog
     * @return
     */
    ResponseDto queryTransferResult(VAcctTransferLog vAcctTransferLog);
}

