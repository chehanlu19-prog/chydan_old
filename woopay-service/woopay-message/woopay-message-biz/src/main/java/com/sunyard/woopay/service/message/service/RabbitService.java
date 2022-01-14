//package com.sunyard.woopay.service.message.service;
//
//import org.springframework.amqp.core.Message;
//import org.springframework.amqp.core.MessageProperties;
//import org.springframework.amqp.rabbit.connection.CorrelationData;
//
///**
// * @author wd
// * @program: woopay
// * @description: 队列业务接口
// * @date 2021-03-16 09:04:00
// * @Version 1.0
// */
//public interface RabbitService<T> {
//
////    void confirm(CorrelationData correlationData, boolean ack, String cause);
////
////    void returnedMessage(Message message, int replyCode, String replyText, String exchange, String routingKey);
////
////    void send(T msg, Integer delay);
//
//
//	void confirm(CorrelationData correlationData, boolean ack, String cause);
//
//	void returnedMessage(Message message, int replyCode, String replyText, String exchange, String routingKey);
//
//	void send(String msg, String exchangeName, String routeKey);
//
//	long getRetryCount(MessageProperties messageProperties);
//
//	void sendMsgDelay(String exchangeName, String routeKey, T msg, Integer delay);
//
//}
