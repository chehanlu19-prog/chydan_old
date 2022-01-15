package com.sunyard.woopay.service.message.service.impl;

import cn.hutool.http.HttpUtil;
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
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

	@Override
	public MessageNotifyResult sendMessageByRoute(MessageNotify messageNotify) {
		// 发送数据
		String sendData = messageNotify.getEventContent();
		// 发送地址
		String sendUrl = messageNotify.getNotifyTask().getDestination();

		MessageNotifyResult result = null;
		try {
			// 执行发送
			String responseMsg = HttpUtil.post(sendUrl, sendData);
			//从配置中获取返回值
			result = new MessageNotifyResult(true, responseMsg);
		} catch (Exception e) {
			log.error("发送http消息通知出现异常:{}", sendData, e);
			result = new MessageNotifyResult(false, e.getMessage());
		}
		return sendMessageService.dealSendResult(result,messageNotify);
	}
}
