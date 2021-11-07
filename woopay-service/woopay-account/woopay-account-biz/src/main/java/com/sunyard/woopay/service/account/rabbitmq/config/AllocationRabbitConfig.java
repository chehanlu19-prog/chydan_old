package com.sunyard.woopay.service.account.rabbitmq.config;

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
 * @Author: daoq.c
 * @DateTime: 2021/4/14 0014 10:18
 * @Description: 分账类交易队列
 */
@Slf4j
@Data
@Configuration
public class AllocationRabbitConfig {

	@Value("${account.allocation.exchange.name}")
	private String allocationExchangeName;

	@Value("${account.allocation.exchange.durable}")
	private boolean allocationExchangeDurable;

	@Value("${account.allocation.queue.name}")
	private String allocationQueueName;

	@Value("${account.allocation.queue.durable}")
	private boolean allocationQueueDurable;

	@Value("${account.allocation.report.key}")
	private String allocationRouteKey;

	@Bean
	CustomExchange allocationExchange() {
		Map<String,Object> map = new HashMap<String,Object>();
		map.put("x-delayed-type", "direct");
		return new CustomExchange(
				allocationExchangeName, "x-delayed-message", allocationExchangeDurable, false, map);
	}

	@Bean
	public Queue allocationAcctDirectQueue() {
		return new Queue(allocationQueueName, allocationQueueDurable);
	}

	@Bean
	Binding bindingDirectAllocationAcct() {
		return BindingBuilder.bind(allocationAcctDirectQueue()).
				to(allocationExchange()).with(allocationRouteKey).noargs();
	}
}
