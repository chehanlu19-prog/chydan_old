package com.sunyard.woopay.service.message.service;


import com.kuye.chydan.service.message.dto.MessageNotifyDto;
import com.kuye.chydan.service.message.dto.MessageNotifyResult;

/**
 * @author wd
 * @program: woopay
 * @description: 发送通知业务
 * @date 2022-01-11 19:38:59
 * @Version 1.0
 */
public interface SendMessageByRouteService {

	MessageNotifyResult sendMessageByRoute(MessageNotifyDto messageNotify);



}
