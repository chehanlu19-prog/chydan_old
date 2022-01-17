package com.sunyard.woopay.service.message.service.impl;

import cn.hutool.json.JSONUtil;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.mq.servcie.RabbitService;
import com.sunyard.woopay.service.message.config.MessageNotifyMQConfig;
import com.sunyard.woopay.service.message.config.SendMessageQueryConfig;
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.entity.RouteRule;
import com.sunyard.woopay.service.message.factory.ServiceComFactory;
import com.sunyard.woopay.service.message.service.SendMessageByRouteService;
import com.sunyard.woopay.service.message.service.SendMessageService;
import com.sunyard.woopay.service.message.tools.PageMessageTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.config.annotation.web.configurers.oauth2.client.OAuth2LoginConfigurer;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UnsupportedEncodingException;


/**
 * @author wd
 * @program: woopay
 * @description: 从队列中读取消息
 * @date 2021-03-16 09:04:31
 * @Version 1.0
 */
@Slf4j
@Service
public class ReadMessageFromQueueServiceImpl {

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	private MessageNotifyMQConfig mqExchangeConfig;

	@Autowired
	private SendMessageQueryConfig config;

    @Autowired
    private SendMessageService sendMessageService;

	@Autowired
	private ServiceComFactory serviceFactory;

    @Autowired
	private SendMessageQueryConfig sendMessageQueryConfig;

	/**
     * 读取消息并通知
     * @param channel
     * @param message
     */
	@RabbitListener(queues="${notify.queue.name}")
	@RabbitHandler
    public void notify( Channel channel, Message message) throws IOException {
		MessageNotify messageNotify = new MessageNotify();
		if (message.getMessageProperties().getDeliveryTag() >= 5) {
			// 确认消息，从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
			return;
		}
		String msg = new String(message.getBody(),"UTF-8");
		log.info("收到消息队列中的消息: " +msg);
		MessageDto messageDto = JSONUtil.toBean(msg, MessageDto.class);
		String messageNotifyStr = messageDto.getMessageData();
		messageNotify = JSONUtil.toBean(messageNotifyStr, MessageNotify.class);
		try {
			// 发送规则
			RouteRule routeRule = messageNotify.getMessageEvent().getRouteRule();
			// 路由规则
			String routeCompnent = routeRule.getRouteComponent();
			SendMessageByRouteService sendMessageByRouteService = serviceFactory.getBean(
					"SendMessageByRouteService" + routeCompnent,
					SendMessageByRouteService.class);
			MessageNotifyResult result = sendMessageByRouteService.sendMessageByRoute(messageNotify);
			// 消息发送成功后从队列中移除
			if (result.isResult()) {
				return;
			}
			log.info("消息发送失败");
			// 消息发送失败根据重试规则决定是否重试
			boolean retry = sendMessageService.retry(messageNotify);
			if (!retry) {
				return;
			}
			log.info("开启重试");
			// 是否剩余重试次数
			boolean retryCount = sendMessageService.retryCountResidue(messageNotify);
			// 没有剩余重试次数, 更新数据库通知失败
			if (!retryCount) {
				sendMessageService.failTask(messageNotify.getNotifyTask());
				return;
			}
			log.info("存在重试次数");
			// 下次通知时间 单位为秒
			int nextTime = sendMessageService.getNextNotifyTime(messageNotify);
			//组装回队列的消息
			messageDto.setNotifyCount(messageNotify.getNotifyCount()+1);
			String sendMessage = JSONUtil.toJsonStr(messageDto);
			rabbitService.sendMsgDelay(mqExchangeConfig.getExchangeName(),config.getRouteKey(),sendMessage,nextTime);
		} catch (Exception e) {
			// 是否剩余重试次数
			boolean retryCount = sendMessageService.retryCountResidue(messageNotify);
			if (retryCount) {
				log.error("处理通知消息异常,重新放回队列,延时{}秒处理:", messageNotify.getNotifyCount() * 10, e);
				messageDto.setNotifyCount(messageNotify.getNotifyCount()+1);
				//发送通知消息
				rabbitService.sendMsgDelay(mqExchangeConfig.getExchangeName(),config.getRouteKey(),JSONUtil.toJsonStr(messageDto),messageNotify.getNotifyCount()*10*1000);
			} else {
				sendMessageService.failTask(messageNotify.getNotifyTask());
			}
		}

	}
}