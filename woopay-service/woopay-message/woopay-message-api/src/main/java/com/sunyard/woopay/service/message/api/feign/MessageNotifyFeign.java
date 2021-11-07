package com.sunyard.woopay.service.message.api.feign;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.message.dto.MessageNotifyResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author wd
 * @program: woopay
 * @description: 核心feign服务
 * @date 2021-03-23 10:47:51
 * @Version 1.0
 */
@Service
@FeignClient(value = "woopay-message-biz")
public interface MessageNotifyFeign {
    /**
     * 发送消息通知
     *
     * @param messageNotifyRequest
     * @return
     */
    @PostMapping("/message/notify/postMessage")
    R<MessageNotifyResponseDto> postMessage(@RequestBody MessageNotifyRequestDto messageNotifyRequest);
}
