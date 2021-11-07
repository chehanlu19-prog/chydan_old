package com.sunyard.woopay.service.recon.rabbitmq.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.service.recon.rabbitmq.RabbitService;
import com.sunyard.woopay.service.recon.rabbitmq.config.BoaRabbitConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.core.RabbitTemplate.ReturnCallback;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/29 0029 15:45
 * @Description: TODO
 */
@Slf4j
@Service
public class RabbitServiceImpl implements RabbitService, RabbitTemplate.ConfirmCallback, ReturnCallback {

	@Resource
    private RabbitTemplate rabbitTemplate;

    @Resource
    private BoaRabbitConfig boaRabbitConfig;

    /**
     * 确认信息发送结果
     *
     * @param correlationData
     * @param ack
     * @param cause
     */
    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
            log.info("消息发送成功:" + correlationData);
			log.info("确认结果："+ack);
			log.info("失败原因："+cause);

		} else {
            log.info("消息发送失败:" + cause);
        }

    }

    /**
     * 获取返回结果
     *
     * @param message
     * @param replyCode
     * @param replyText
     * @param exchange
     * @param routingKey
     */
    @Override
    public void returnedMessage(Message message, int replyCode, String replyText, String exchange, String routingKey) {
        log.info(message.getMessageProperties().getCorrelationId() + " 消息发送失败:");
    }

    /**
     * 获取重试次数
     * @param messageProperties
     * @return
     */
    @Override
    public long getRetryCount(MessageProperties messageProperties) {
        Long retryCount = 0L;
        if (null != messageProperties) {
            List<Map<String, ?>> deaths = messageProperties.getXDeathHeader();
            if (deaths != null && deaths.size() > 0) {
                Map<String, Object> death = (Map<String, Object>)deaths.get(0);
                retryCount = (Long)death.get("count");
            }
        }
        return retryCount;
    }

//    @Async
	@Override
	public void sendTaskMsg(Map<String, Object> paramMap) {
    	// 组装消息
		MessageDto msg = new MessageDto();
		msg.setMessageId(String.valueOf(UUID.randomUUID()));
		msg.setNotifyCount(0);
		msg.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
		msg.setMessageData(JSONObject.toJSONString(paramMap));

        rabbitTemplate.setConfirmCallback(this);
        rabbitTemplate.setReturnCallback(this);

		log.info("开始发送消息:" + msg);
		rabbitTemplate.convertAndSend(boaRabbitConfig.getBoaExchangeName(), boaRabbitConfig.getBoaRouteKey(), msg);
		log.info("消息发送完毕！");
	}
}
