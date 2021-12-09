package com.sunyard.woopay.service.channel.cpcn.service;

import payment.api.notice.NoticeRequest;

public interface NotifyService {

    /**
     * 处理报文
     * @param noticeRequest
     */
    void execute(NoticeRequest noticeRequest) throws Exception;
}
