package com.sunyard.woopay.service.channel.cpcn.service;

import payment.api.tx.TxBaseRequest;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/11/22 9:45
 */
public interface TxnSendService {


    /**
     * 发送中金
     *
     * @param baseRequest
     * @param url
     * @return
     * @throws Exception
     */
    String execute(String url, TxBaseRequest baseRequest) throws Exception;
}
