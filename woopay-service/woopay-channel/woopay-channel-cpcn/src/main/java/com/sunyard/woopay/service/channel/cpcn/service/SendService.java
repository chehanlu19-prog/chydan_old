package com.sunyard.woopay.service.channel.cpcn.service;


import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;

import java.io.UnsupportedEncodingException;

/**
 * 发送请求至中金
 */
public interface SendService {

    /**
     * 组装报文并发送
     * @param request
     * @return
     * @throws UnsupportedEncodingException
     * @throws Exception
     */
    String execute(BaseRequest request) throws Exception;
}
