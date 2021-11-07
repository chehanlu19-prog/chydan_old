package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceResetPwdProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceSmsCodeProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceUpdatePwdProvideReqDto;

/**
 * @author daoq.c
 * @version 1.0
 * @Description: 电子账簿交易授权码
 */
public interface BalancePasswordService {

    /**
     * 电子账簿交易授权码重置-获取短信验证码
     * @param reqDto
     * @return
     */
    ResponseDto resetPwdSmsCode(BalanceSmsCodeProvideReqDto reqDto);

    /**
     * 电子账簿交易授权码重置
     * @param reqDto
     * @return
     */
    ResponseDto resetPassword(BalanceResetPwdProvideReqDto reqDto);

    /**
     * 电子账簿交易授权码修改
     * @param reqDto
     * @return
     */
    ResponseDto updatePassword(BalanceUpdatePwdProvideReqDto reqDto);

}
