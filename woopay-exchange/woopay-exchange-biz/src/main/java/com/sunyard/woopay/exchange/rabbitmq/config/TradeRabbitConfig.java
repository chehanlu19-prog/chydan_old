package com.sunyard.woopay.exchange.rabbitmq.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.CustomExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: Rabbitmq配置类
 * @date 2021-05-12 09:59:28
 * @Version 1.0
 */
@Slf4j
@Data
@Configuration
public class TradeRabbitConfig {

	/**
	 * 渠道支付结果存放队列配置
	 */
	@Value("${order.direct2.exchange.name}")
	private String payResultByChannelExchangeName;

	@Value("${order.direct2.exchange.durable}")
	private boolean payResultByChannelExchangeDurable;

	@Value("${order.direct2.queue.name}")
	private String payResultByChannelQueueName;

	@Value("${order.direct2.queue.durable}")
	private boolean payResultByChannelQueueDurable;

	@Value("${order.direct2.report.key}")
	private String payResultByChannelRouteKey;

	@Bean
	CustomExchange payResultByChannelExchange() {
		Map<String,Object> map = new HashMap<String,Object>();
		map.put("x-delayed-type", "direct");
		return new CustomExchange(
				payResultByChannelExchangeName, "x-delayed-message", payResultByChannelExchangeDurable, false, map);
	}

	@Bean
	public Queue payResultByChannelDirectQueue() {
		return new Queue(payResultByChannelQueueName, payResultByChannelQueueDurable);
	}

	@Bean
	Binding bindingPayResultByChannelExchangeAndRoute() {
		return BindingBuilder.bind(payResultByChannelDirectQueue()).
				to(payResultByChannelExchange()).with(payResultByChannelRouteKey).noargs();
	}




	/**
	 * 账户系统支付接账结果存放队列配置
	 */
	@Value("${order.direct4.exchange.name}")
	private String payResultByAcctExchangeName;

	@Value("${order.direct4.exchange.durable}")
	private boolean payResultByAcctExchangeDurable;

	@Value("${order.direct4.queue.name}")
	private String payResultByAcctQueueName;

	@Value("${order.direct4.queue.durable}")
	private boolean payResultByAcctQueueDurable;

	@Value("${order.direct4.report.key}")
	private String payResultByAcctRouteKey;

	@Bean
	CustomExchange payResultByAcctExchange() {
		Map<String,Object> map = new HashMap<String,Object>();
		map.put("x-delayed-type", "direct");
		return new CustomExchange(
				payResultByAcctExchangeName, "x-delayed-message", payResultByAcctExchangeDurable, false, map);
	}

	@Bean
	public Queue payResultByAcctDirectQueue() {
		return new Queue(payResultByAcctQueueName, payResultByAcctQueueDurable);
	}

	@Bean
	Binding bindingPayResultByAcctExchangeAndRoute() {
		return BindingBuilder.bind(payResultByAcctDirectQueue()).
				to(payResultByAcctExchange()).with(payResultByAcctRouteKey).noargs();
	}



}
