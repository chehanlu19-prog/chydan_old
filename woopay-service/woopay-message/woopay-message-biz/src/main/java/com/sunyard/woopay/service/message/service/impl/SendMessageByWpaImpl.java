package com.sunyard.woopay.service.message.service.impl;

import cn.hutool.json.JSONUtil;
import com.kuye.chydan.service.message.dto.MessageNotifyDto;
import com.kuye.chydan.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.service.DataRuleService;
import com.sunyard.woopay.service.message.service.SendMessageByRouteService;
import com.sunyard.woopay.service.message.service.SendMessageService;
import com.sunyard.woopay.service.message.service.util.JsonDealUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 微信公众号发送通知
 * @date 2022-01-11 19:49:50
 * @Version 1.0
 */
@Slf4j
@Service("SendMessageByRouteServiceWPA")
public class SendMessageByWpaImpl implements SendMessageByRouteService {

	@Autowired
	private SendMessageService sendMessageService;

	@Autowired
	private DataRuleService dataRuleService;

	@Autowired
	private JsonDealUtil jsonDealUtil;

	@Override
	public MessageNotifyResult sendMessageByRoute(MessageNotifyDto messageNotify) {
		MessageNotifyResult result = null;
		//组装微信公众号通知消息请求参数
		Map<String,String> packageMap = jsonDealUtil.packageSendJson(messageNotify);
		String sendJson = packageMap.get("sendMessageReqContent");
		String metaData = JSONUtil.toJsonStr(packageMap);
		//微信小程序将给公众号的请求参数放入事件内容中
		messageNotify.setEventContent(sendJson);
		//暂将公众号通知消息相关信息存放到messageNotify.MessageEvent.MetaData中；
		messageNotify.getMessageEvent().setMetaData(metaData);
		messageNotify.getNotifyTask().setContent(sendJson);
		//微信公众号将给公众号的请求参数放入事件内容中
		messageNotify.setEventContent(sendJson);
		log.info("=================》消息中心开始发送消息到微信公众号，发送的请求参数为：{}",sendJson);
		//发送小程序通知
		result = dataRuleService.sendMessageByDataRule(messageNotify,sendJson);
		log.info("=================》收到微信公众号返回消息中心的响应结果信息：{}",result.getReturnMessage());
		return sendMessageService.dealSendResult(result,messageNotify);
	}
}
