package com.sunyard.woopay.service.account.handler.impl;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceAcctsQuerySysProvideReqDto;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.feign.OutAccountSystemApi;
import com.sunyard.woopay.service.account.handler.BalanceHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/7 0007 23:22
 * @Description: 电子账簿
 */
@Slf4j
@Service
public class BalanceHandlerImpl implements BalanceHandler {

    @Autowired
    private OutAccountSystemApi outAccountSystemApi;

    @Override
    public ResponseDto queryBalanceData(VBalanceAcctInfo vBalanceAcctInfo) {
        try {
            BalanceAcctsQuerySysProvideReqDto provideReqDto = new BalanceAcctsQuerySysProvideReqDto();
            provideReqDto.setBalanceAcctId(vBalanceAcctInfo.getRefBalanceAcctId());
            ResponseDto responseDto = outAccountSystemApi.queryBalanceData(provideReqDto, SecurityConstants.FROM_IN);
            return responseDto;
        } catch (Exception e) {
            log.error("调用云直通-电子账簿查询接口，执行失败", e);
            throw new AccountException(AcctBusinessError.BALANCE_REQUEST_NET_ERROR);
        }
    }
}
