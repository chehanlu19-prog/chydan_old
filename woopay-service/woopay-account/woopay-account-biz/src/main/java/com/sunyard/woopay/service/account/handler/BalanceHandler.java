package com.sunyard.woopay.service.account.handler;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/6 0006 17:56
 * @Description: 退款下账
 */
public interface BalanceHandler {

    /**
     * 查询电子账簿
     * @param vBalanceAcctInfo
     * @return
     */
    ResponseDto queryBalanceData(VBalanceAcctInfo vBalanceAcctInfo);

}
