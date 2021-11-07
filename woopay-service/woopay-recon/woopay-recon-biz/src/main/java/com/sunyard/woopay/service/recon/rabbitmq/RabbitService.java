package com.sunyard.woopay.service.recon.rabbitmq;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;

import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/29 0029 15:45
 * @Description: TODO
 */
public interface RabbitService {

    void confirm(CorrelationData correlationData, boolean ack, String cause);

    void returnedMessage(Message message, int replyCode, String replyText, String exchange, String routingKey);

    long getRetryCount(MessageProperties messageProperties);

	void sendTaskMsg(Map<String, Object> paramMap);

}
