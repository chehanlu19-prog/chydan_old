package com.sunyard.woopay.service.account.handler;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.entity.VAcctLog;
import com.sunyard.woopay.service.account.entity.VAcctRechargeDetailLog;
import com.sunyard.woopay.service.account.entity.VAcctRechargeLog;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;

import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/6 0006 17:56
 * @Description: 支付充值
 */
public interface DepositAcctHandler {

    /**
     * 预创建即时到账记账流水
     * @param vAcctLog
     * @param vAcctRechargeLogs
     * @param vAcctRechargeDetailLogs
     */
    void precreate(VAcctLog vAcctLog, List<VAcctRechargeLog> vAcctRechargeLogs, List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs);

    /**
     * 合并支付充值主流程
     * @param vAcctRechargeLog
     * @param vAcctLog
     */
    void combinedDepositAsync(List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs, List<VAcctRechargeLog> vAcctRechargeLog, VAcctLog vAcctLog);

    /**
     * 合并支付充值
     * @param vAcctRechargeDetailLogs
     * @param vAcctLog
     */
    ResponseDto combinedDepositHandler(List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs, VAcctLog vAcctLog);

    /**
     * 更新记账结果
     * @param responseDto
     * @param vAcctLog
     * @param vAcctRechargeLogs
     */
    void updateCombinedDepositsResult(ResponseDto responseDto, VAcctLog vAcctLog, List<VAcctRechargeLog> vAcctRechargeLogs, List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs);

    /**
     * 合并支付充值查询
     * @param vAcctLog
     * @return
     */
    ResponseDto queryCombinedDepositHandler(VAcctLog vAcctLog);

    /**
     * 更新合并支付充值结果
     * @param vAcctLog
     * @param vAcctRechargeLogs
     * @param vBalanceAcctInfos
     */
    void updateCombinedDeposits(VAcctLog vAcctLog, List<VAcctRechargeLog> vAcctRechargeLogs, List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs, List<VBalanceAcctInfo> vBalanceAcctInfos);

    /**
     * 及时到账记账交易，消息通知
     * @param vAcctRechargeLogs
     * @param vAcctLog
     */
    void sendMsgToMq(List<VAcctRechargeLog> vAcctRechargeLogs, VAcctLog vAcctLog);
}
