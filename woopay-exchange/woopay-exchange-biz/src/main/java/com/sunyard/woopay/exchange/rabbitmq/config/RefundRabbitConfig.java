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
public class RefundRabbitConfig {


	/**
	 * 核心退款发起队列配置
	 */
	@Value("${order.direct1.exchange.name}")
	private String refundByCoreExchangeName;

	@Value("${order.direct1.exchange.durable}")
	private boolean refundByCoreExchangeDurable;

	@Value("${order.direct1.queue.name}")
	private String refundByCoreQueueName;

	@Value("${order.direct1.queue.durable}")
	private boolean refundByCoreQueueDurable;

	@Value("${order.direct1.report.key}")
	private String refundByCoreRouteKey;



	@Bean
	CustomExchange refundrByCoreExchange() {
		Map<String,Object> map = new HashMap<String,Object>();
		map.put("x-delayed-type", "direct");
		return new CustomExchange(
				refundByCoreExchangeName, "x-delayed-message", refundByCoreExchangeDurable, false, map);
	}

	@Bean
	public Queue refundrByCoreDirectQueue() {
		return new Queue(refundByCoreQueueName, refundByCoreQueueDurable);
	}

	@Bean
	Binding bindingRefundByCoreExchangAndRoute() {
		return BindingBuilder.bind(refundrByCoreDirectQueue()).
				to(refundrByCoreExchange()).with(refundByCoreRouteKey).noargs();
	}




	/**
	 * 账户系统退款结果响应队列配置
	 */
	@Value("${order.direct3.exchange.name}")
	private String refundToAcctExchangeName;

	@Value("${order.direct3.exchange.durable}")
	private boolean refundToAcctExchangeDurable;

	@Value("${order.direct3.queue.name}")
	private String refundToAcctQueueName;

	@Value("${order.direct3.queue.durable}")
	private boolean refundToAcctQueueDurable;

	@Value("${order.direct3.report.key}")
	private String refundToAcctRouteKey;



	@Bean
	CustomExchange refundrToAcctExchange() {
		Map<String,Object> map = new HashMap<String,Object>();
		map.put("x-delayed-type", "direct");
		return new CustomExchange(
				refundToAcctExchangeName, "x-delayed-message", refundToAcctExchangeDurable, false, map);
	}

	@Bean
	public Queue refundrToAcctDirectQueue() {
		return new Queue(refundToAcctQueueName, refundToAcctQueueDurable);
	}

	@Bean
	Binding bindingRefundToAcctExchangAndRoute() {
		return BindingBuilder.bind(refundrToAcctDirectQueue()).
				to(refundrToAcctExchange()).with(refundToAcctRouteKey).noargs();
	}


}
