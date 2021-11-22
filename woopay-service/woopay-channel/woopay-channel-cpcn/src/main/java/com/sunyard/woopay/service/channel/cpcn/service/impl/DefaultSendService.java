package com.sunyard.woopay.service.channel.cpcn.service.impl;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.sunyard.woopay.service.channel.cpcn.service.SendService;
import com.sunyard.woopay.service.channel.cpcn.service.SignService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/1 19:12
 */
@Slf4j
@Service
public class DefaultSendService implements SendService {

    @Autowired
    private SignService signService;

    @Override
    public String execute(BaseRequest request) throws Exception {
        // 解密报文
        return null;
    }
}
