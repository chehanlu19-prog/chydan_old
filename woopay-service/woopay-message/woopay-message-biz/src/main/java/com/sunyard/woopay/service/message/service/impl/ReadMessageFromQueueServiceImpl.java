package com.sunyard.woopay.service.message.service.impl;

import cn.hutool.json.JSONUtil;
import com.kuye.chydan.service.message.dto.MessageNotifyDto;
import com.kuye.chydan.service.message.dto.MessageNotifyResult;
import com.kuye.chydan.service.message.dto.RouteRuleDto;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.service.message.config.MessageNotifyMQConfig;
import com.sunyard.woopay.service.message.config.SendMessageQueryConfig;
import com.sunyard.woopay.service.message.entity.NotifyTask;
import com.sunyard.woopay.service.message.factory.ServiceComFactory;
import com.sunyard.woopay.service.message.mapper.NotifyTaskMapper;
import com.sunyard.woopay.service.message.rabbitMq.servcie.RabbitService;
import com.sunyard.woopay.service.message.service.SendMessageByRouteService;
import com.sunyard.woopay.service.message.service.SendMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;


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

    @Autowired
	private NotifyTaskMapper notifyTaskMapper;

	/**
     * 读取消息并通知
     * @param channel
     * @param message
     */
	@RabbitListener(queues="${notify.queue.name}")
	@RabbitHandler
    public void notify(String messageContent, Channel channel, Message message) throws IOException {
		MessageNotifyDto messageNotify = JSONUtil.toBean(JSONUtil.parseObj(messageContent), MessageNotifyDto.class);
		if(messageNotify == null){
			log.error("队列中消息内容不存在！！！");
			return;
		}
		// 收到消息后先移除队列中的原始消息
		channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
		try {
			// 通知次数
			int notifyCount = messageNotify.getNotifyCount();
			// 发送规则
			RouteRuleDto routeRule = messageNotify.getMessageEvent().getRouteRule();
			// 路由规则
			String routeCompnent = routeRule.getRouteComponent();
			SendMessageByRouteService sendMessageByRouteService = serviceFactory.getBean(
					"SendMessageByRouteService" + routeCompnent,
					SendMessageByRouteService.class);
			// 推送消息
			MessageNotifyResult result = sendMessageByRouteService.sendMessageByRoute(messageNotify);
			NotifyTask notifyTask = notifyTaskMapper.selectById(messageNotify.getNotifyTask().getTaskId());
			if(notifyTask == null){
				log.error("队列中的消息任务不存在！");
				return;
			}
			// 消息发送成功后从队列中移除
			if (result.isResult()) {
				log.info("任务编号为：{}的通知已经发送成功！！！",notifyTask.getTaskId());
				return;
			}
			log.info("============================>消息发送失败!!!");
			// 消息发送失败根据重试规则决定是否重试 (retry = true 即需要重试)
			boolean retry = sendMessageService.retry(messageNotify);
			if (!retry) {
				return;
			}
			log.info("开启重试============================>");
			// 是否剩余重试次数
			boolean retryCount = sendMessageService.retryCountResidue(messageNotify);
			// 没有剩余重试次数, 更新数据库通知失败
			if (!retryCount) {
				//将消息通知次数更新到任务表中
				messageNotify.getNotifyTask().setSendCnt(notifyCount);
				sendMessageService.failTask(messageNotify.getNotifyTask());
				return;
			}
			// 通知次数加1
			messageNotify.setNotifyCount(notifyCount+1);
			// 下次通知时间 单位为秒
			int nextTime = sendMessageService.getNextNotifyTime(messageNotify);
			log.info("还存在重试次数，下一次重试时间为{}分钟以后！！！",nextTime);
			rabbitService.sendMsgDelay(mqExchangeConfig.getExchangeName(),config.getRouteKey(),JSONUtil.toJsonStr(messageNotify),nextTime);
			//更新任务表中通知的次数
			notifyTask.setNextNotifyTime(String.valueOf(nextTime));
			notifyTask.setSendCnt(notifyCount+1);
			notifyTask.setUpdatedTime(LocalDateTime.now());
			notifyTaskMapper.updateById(notifyTask);
			log.info("====================》消息已经失败第{}次，现已成功放回队列！！！",messageNotify.getNotifyCount());
		} catch (Exception e) {
			log.error("消息中心处理消息发送出现异常！！！");
			// 是否剩余重试次数
			boolean retryCount = sendMessageService.retryCountResidue(messageNotify);
			if (retryCount) {
				messageNotify.setNotifyCount(messageNotify.getNotifyCount()+1);
				log.error("处理通知消息异常,重新放回队列,延时{}秒处理:", messageNotify.getNotifyCount() * 60, e);
				//发送通知消息
				rabbitService.sendMsgDelay(mqExchangeConfig.getExchangeName(),config.getRouteKey(),JSONUtil.toJsonStr(messageNotify),messageNotify.getNotifyCount());
				log.info("====================》处理消息队列中的消息出现异常，现已第{}次放回队列！！！",messageNotify.getNotifyCount());
			} else {
				sendMessageService.failTask(messageNotify.getNotifyTask());
			}
			log.info("=============================================》消息中心处理发送任务id为：【{}】消息通知完毕！！！",messageNotify.getNotifyTask().getTaskId());
		}
	}
}