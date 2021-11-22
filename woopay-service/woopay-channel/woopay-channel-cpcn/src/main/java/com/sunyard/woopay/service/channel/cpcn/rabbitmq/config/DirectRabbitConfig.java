//package com.sunyard.woopay.service.channel.cpcn.rabbitmq.config;
//
//import lombok.Data;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.amqp.core.Binding;
//import org.springframework.amqp.core.BindingBuilder;
//import org.springframework.amqp.core.CustomExchange;
//import org.springframework.amqp.core.Queue;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import java.util.HashMap;
//import java.util.Map;
//
///**
// * @author wd
// * @program: woopay
// * @description: Rabbitmq配置类
// * @date 2021-03-16 08:59:28
// * @Version 1.0
// */
//@Slf4j
//@Configuration
//@Data
//public class DirectRabbitConfig {
//
//	/**
//	 * 渠道支付结果存放队列配置
//	 */
//	@Value("${order.direct.exchange.name}")
//	private String payResultByChannelExchangeName;
//
//	@Value("${order.direct.exchange.durable}")
//	private boolean payResultByChannelExchangeDurable;
//
//	@Value("${order.direct.queue.name}")
//	private String payResultByChannelQueueName;
//
//	@Value("${order.direct.queue.durable}")
//	private boolean payResultByChannelQueueDurable;
//
//	@Value("${order.direct.report.key}")
//	private String payResultByChannelRouteKey;
//
//	@Bean
//	CustomExchange payResultByChannelExchange() {
//		Map<String,Object> map = new HashMap<String,Object>();
//		map.put("x-delayed-type", "direct");
//		return new CustomExchange(
//				payResultByChannelExchangeName, "x-delayed-message", payResultByChannelExchangeDurable, false, map);
//	}
//
//	@Bean
//	public Queue payResultByChannelDirectQueue() {
//		return new Queue(payResultByChannelQueueName, payResultByChannelQueueDurable);
//	}
//
//	@Bean
//	Binding bindingPayResultByChannelExchangeAndRoute() {
//		return BindingBuilder.bind(payResultByChannelDirectQueue()).
//				to(payResultByChannelExchange()).with(payResultByChannelRouteKey).noargs();
//	}
//}
