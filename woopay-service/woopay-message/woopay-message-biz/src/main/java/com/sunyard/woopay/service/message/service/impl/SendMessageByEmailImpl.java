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
 * @description: 邮箱发送通知
 * @date 2022-01-11 19:46:47
 * @Version 1.0
 */
@Service("SendMessageByRouteServiceEMAIL")
public class SendMessageByEmailImpl implements SendMessageByRouteService {

	@Autowired
	private SendMessageService sendMessageService;

	@Override
	public MessageNotifyResult sendMessageByRoute(MessageNotify messageNotify) {
		return new MessageNotifyResult(false,"暂不支持邮件发送通知！");
	}
}
