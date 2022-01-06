package com.sunyard.woopay.service.channel.cpcn.service;

import org.w3c.dom.Document;

public interface NotifyService {

    /**
     * 处理报文
     * @param noticeRequest
     */
    void execute(Document document) throws Exception;
}
