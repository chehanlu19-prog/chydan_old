package com.sunyard.woopay.service.channel.cpcn.service.impl;

import com.sunyard.woopay.service.channel.cpcn.service.NotifyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/9 13:46
 */
@Slf4j
@Service("2838")
@Qualifier
public class B2CNotifyServiceRefundImpl implements NotifyService {
    @Override
    public void execute(String message) {
        log.info("收到中金B2C渠道退款通知消息:{}", message);

    }
}
