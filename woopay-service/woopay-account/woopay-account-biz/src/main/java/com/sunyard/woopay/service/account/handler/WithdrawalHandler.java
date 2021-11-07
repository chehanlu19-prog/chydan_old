package com.sunyard.woopay.service.account.handler;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.entity.VAcctWithdrawalsLog;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 15:16
 * @Description: 提现处理
 */
public interface WithdrawalHandler {

    /**
     * 提现创建
     * @param vAcctWithdrawalsLog
     * @param vBalanceAcctInfo
     * @return
     */
    ResponseDto withdrawalCreate(VAcctWithdrawalsLog vAcctWithdrawalsLog, VBalanceAcctInfo vBalanceAcctInfo);

    /**
     * 更新处理提现结果
     * @param result
     * @param vAcctWithdrawalsLog
     */
    void updateWithdrawalsResult(ResponseDto result, VAcctWithdrawalsLog vAcctWithdrawalsLog);

    /**
     * 提现查询
     * @param vAcctWithdrawalsLog
     * @return
     */
    ResponseDto withdrawalQuery(VAcctWithdrawalsLog vAcctWithdrawalsLog);
}
