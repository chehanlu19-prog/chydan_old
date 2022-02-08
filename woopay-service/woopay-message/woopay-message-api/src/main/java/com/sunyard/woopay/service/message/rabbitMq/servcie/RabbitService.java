package com.sunyard.woopay.service.message.rabbitMq.servcie;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;

/**
 * @author xin.zh
 * @program: woopay
 * @description: 队列业务接口
 * @date 2021-03-16 09:04:00
 * @Version 1.0
 */
public interface RabbitService<T> {

    void confirm(CorrelationData correlationData, boolean ack, String cause);

    void returnedMessage(Message message, int replyCode, String replyText, String exchange, String routingKey);

    void send(String msg, String exchangeName, String routeKey);

    long getRetryCount(MessageProperties messageProperties);

    void sendMsgDelay(String exchangeName, String routeKey, String msg, Integer delay);

}
