package com.sunyard.woopay.service.message.service.impl;

import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.service.DataRuleService;
import com.sunyard.woopay.service.message.service.SendMessageByRouteService;
import com.sunyard.woopay.service.message.service.SendMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author wd
 * @program: woopay
 * @description: http发送通知
 * @date 2022-01-11 19:41:42
 * @Version 1.0
 */
@Slf4j
@Service("SendMessageByRouteServiceHTTP")
public class SendMessageByHttpImpl implements SendMessageByRouteService {

	@Autowired
	private SendMessageService sendMessageService;

	@Autowired
	private DataRuleService dataRuleService;

	@Override
	public MessageNotifyResult sendMessageByRoute(MessageNotify messageNotify) {
		// 发送数据
		String sendData = messageNotify.getEventContent();
		MessageNotifyResult result = dataRuleService.sendMessageByDataRule(messageNotify,sendData);
		return sendMessageService.dealSendResult(result,messageNotify);
	}
}
