package com.sunyard.woopay.service.order.service;

public interface NotifyService {

    /**
     * 发送消息
     * @param noticeRequest
     */
    void sendMessage(String message);
}
