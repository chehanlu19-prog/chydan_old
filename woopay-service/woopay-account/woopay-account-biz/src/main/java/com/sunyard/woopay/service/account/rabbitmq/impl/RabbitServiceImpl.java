package com.sunyard.woopay.service.account.rabbitmq.impl;

import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.service.account.rabbitmq.RabbitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.core.RabbitTemplate.ReturnCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/29 0029 15:45
 * @Description: TODO
 */
@Slf4j
@Service
public class RabbitServiceImpl implements RabbitService<MessageDto>, RabbitTemplate.ConfirmCallback, ReturnCallback {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @PostConstruct
    public void init() {
        rabbitTemplate.setConfirmCallback(this);
        rabbitTemplate.setReturnCallback(this);
        log.info("rabbitmq 通道初始化成功！");
    }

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

    /**
     * 发送消息
     *
     * @param msg
     */
    @Override
    public void sendMsgDelay(String exchangeName, String routeKey, MessageDto msg, Integer delay) {
        log.info("开始发送消息:" + msg);
        rabbitTemplate.convertAndSend(exchangeName, routeKey, msg, message -> {
            message.getMessageProperties().setDelay(delay*60*1000);
            return message;
        });
        log.info("消息发送完毕！");
    }
}
