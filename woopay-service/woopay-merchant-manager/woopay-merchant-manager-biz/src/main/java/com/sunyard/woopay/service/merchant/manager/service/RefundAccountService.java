package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.trade.RefundProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.RefundQueryProvideReqDto;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/7 0007 13:55
 * @Description: TODO
 */
public interface RefundAccountService {

    ResponseDto create(RefundProvideReqDto reqDto);

    ResponseDto query(RefundQueryProvideReqDto reqDto);
}
