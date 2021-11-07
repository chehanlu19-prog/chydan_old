package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.trade.SeparateAccountProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.SeparateAccountQueryProvideReqDto;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/7 0007 13:55
 * @Description: TODO
 */
public interface SeparateAccountService {

    ResponseDto create(SeparateAccountProvideReqDto reqDto);

    ResponseDto query(SeparateAccountQueryProvideReqDto reqDto);
}
