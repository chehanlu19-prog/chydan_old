package com.sunyard.woopay.service.account.service;

import com.sunyard.woopay.service.account.dto.req.OpenAccountReqDto;

/**
 * 开户申请服务
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
public interface OpenAccountService {

    /**
     * 开通账户
     * @param openAccountReqDto
     */
    void execute(OpenAccountReqDto openAccountReqDto);
}
