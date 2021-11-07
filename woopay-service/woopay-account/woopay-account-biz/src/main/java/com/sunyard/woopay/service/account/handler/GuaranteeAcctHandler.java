package com.sunyard.woopay.service.account.handler;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.entity.VAcctConsumeDetailLog;
import com.sunyard.woopay.service.account.entity.VAcctConsumeLog;
import com.sunyard.woopay.service.account.entity.VAcctLog;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;

import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/6 0006 17:56
 * @Description: 支付充值
 */
public interface GuaranteeAcctHandler {

    /**
     * 异步担保下单（主流程）
     * @param vAcctConsumeLogs
     * @param vAcctLog
     */
    void combinedGuaranteeAsync(List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs, List<VAcctConsumeLog> vAcctConsumeLogs, VAcctLog vAcctLog);

    /**
     * 合并支付担保下单
     * @param vAcctConsumeDetailLogs
     * @param vAcctLog
     */
    ResponseDto combinedGuaranteeHandler(List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs, VAcctLog vAcctLog);

    /**
     * 创建担保下单记账流水
     * @param vAcctLog
     * @param vAcctConsumeLogs
     */
    void precreate(VAcctLog vAcctLog, List<VAcctConsumeLog> vAcctConsumeLogs, List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs);

    /**
     * 更新订单结果
     * @param guaranteeResponse
     * @param vAcctLog
     * @param vAcctConsumeLogs
     */
    void updateGuaranteeResult(ResponseDto guaranteeResponse, VAcctLog vAcctLog, List<VAcctConsumeLog> vAcctConsumeLogs, List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs);

    /**
     * 合并支付担保下单结果查询
     * @param vAcctLog
     * @return
     */
    ResponseDto queryCombinedGuaranteeHandler(VAcctLog vAcctLog);

    /**
     * 更新合并支付担保下单结果
     * @param vAcctLog
     * @param vAcctConsumeLogList
     * @param vBalanceAcctInfos
     */
    void updateGuaranteePayment(VAcctLog vAcctLog, List<VAcctConsumeLog> vAcctConsumeLogList, List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs, List<VBalanceAcctInfo> vBalanceAcctInfos);

    /**
     * 担保下单交易，消息通知
     * @param vAcctConsumeLogs
     * @param vAcctLog
     */
    void sendMsgToMq(List<VAcctConsumeLog> vAcctConsumeLogs, VAcctLog vAcctLog);
}
