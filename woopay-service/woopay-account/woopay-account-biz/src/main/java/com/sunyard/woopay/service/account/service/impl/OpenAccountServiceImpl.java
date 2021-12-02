package com.sunyard.woopay.service.account.service.impl;

import com.sunyard.woopay.service.account.dto.req.OpenAccountReqDto;
import com.sunyard.woopay.service.account.service.OpenAccountService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class OpenAccountServiceImpl implements OpenAccountService {

    /**
     * 异步处理账户开通申请
     */
    @Async
    @Override
    public void execute(OpenAccountReqDto openAccountReqDto) {
        // TODO

    }
}
