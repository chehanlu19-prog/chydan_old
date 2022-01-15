//package com.sunyard.woopay.service.message.service.impl;
//
//import com.sunyard.woopay.service.message.config.MessageNotifyMQConfig;
//import com.sunyard.woopay.service.message.dto.MessageNotify;
//import com.sunyard.woopay.service.message.service.RabbitService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.amqp.core.Message;
//import org.springframework.amqp.rabbit.connection.CorrelationData;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.amqp.rabbit.core.RabbitTemplate.ReturnCallback;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import javax.annotation.PostConstruct;
//
///**
// * @author wd
// * @program: woopay
// * @description: 发送消息到队列中
// * @date 2021-03-16 09:04:31
// * @Version 1.0
// */
//@Slf4j
//@Service
//public class SendMessageToQueueServiceImpl implements RabbitService<MessageNotify>, RabbitTemplate.ConfirmCallback, ReturnCallback {
//
//    @Autowired
//    private RabbitTemplate rabbitTemplate;
//
//    @Autowired
//    private MessageNotifyMQConfig messageNotifyMQConfig;
//
//    @PostConstruct
//    public void init() {
//        rabbitTemplate.setConfirmCallback(this);
//        rabbitTemplate.setReturnCallback(this);
//        log.info("rabbitmq 通道初始化成功！");
//    }
//
//    /**
//     * 确认信息发送结果
//     *
//     * @param correlationData
//     * @param ack
//     * @param cause
//     */
//    @Override
//    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
//        if (ack) {
//            log.info("消息发送成功:" + correlationData);
//        } else {
//            log.info("消息发送失败:" + cause);
//        }
//
//    }
//
//    /**
//     * 获取返回结果
//     *
//     * @param message
//     * @param replyCode
//     * @param replyText
//     * @param exchange
//     * @param routingKey
//     */
//    @Override
//    public void returnedMessage(Message message, int replyCode, String replyText, String exchange, String routingKey) {
//        log.info(message.getMessageProperties().getCorrelationId() + " 消息发送失败:");
//    }
//
//    /**
//     * 发送消息
//     *
//     * @param msg
//     */
//    @Override
//    public void send(MessageNotify msg, Integer delay) {
//        log.info("开始发送消息:" + msg);
//        rabbitTemplate.convertAndSend(messageNotifyMQConfig.getNotifyExchangeName(), messageNotifyMQConfig.getNotifyRouteKey(), msg, message -> {
//            message.getMessageProperties().setDelay(delay);
//            return message;
//        });
//        log.info("消息发送完毕！");
//    }
//}
