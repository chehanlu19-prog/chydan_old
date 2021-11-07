package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.trade.WithdrawalsProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.WithdrawalsQueryProvideReqDto;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/23 0023 17:39
 * @Description: 提现类接口
 */
public interface WithdrawalsService {

    /**
     * 提现创建
     * @param req
     * @return
     */
    ResponseDto create(WithdrawalsProvideReqDto req);

    /**
     * 提现查询
     * @param req
     * @return
     */
    ResponseDto query(WithdrawalsQueryProvideReqDto req);
}
