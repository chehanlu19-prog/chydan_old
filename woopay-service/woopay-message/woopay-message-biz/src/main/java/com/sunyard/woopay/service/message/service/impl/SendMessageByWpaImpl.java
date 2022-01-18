package com.sunyard.woopay.service.message.service.impl;

import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.service.SendMessageByRouteService;
import com.sunyard.woopay.service.message.service.SendMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author wd
 * @program: woopay
 * @description: 微信公众号发送通知
 * @date 2022-01-11 19:49:50
 * @Version 1.0
 */
@Service("SendMessageByRouteServiceWPA")
public class SendMessageByWpaImpl implements SendMessageByRouteService {

	@Autowired
	private SendMessageService sendMessageService;

	@Override
	public MessageNotifyResult sendMessageByRoute(MessageNotify messageNotify) {
		return new MessageNotifyResult(false,"暂不支持公众号发送通知！");
	}
}
