package com.sunyard.woopay.service.channel.cpcn.service;

public interface NotifyService {

    /**
     * 处理报文
     * @param message
     */
    void execute(String message);
}
