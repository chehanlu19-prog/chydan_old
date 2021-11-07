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
 * @Description: 用户进件结果查询队列配置
 */
@Slf4j
@Data
@Configuration
public class ApplyRabbitConfig {

	@Value("${account.apply.exchange.name}")
	private String accountApplyExchangeName;

	@Value("${account.apply.exchange.durable}")
	private boolean accountApplyExchangeDurable;

	@Value("${account.apply.queue.name}")
	private String accountApplyQueueName;

	@Value("${account.apply.queue.durable}")
	private boolean accountApplyQueueDurable;

	@Value("${account.apply.report.key}")
	private String accountApplyRouteKey;

	@Bean
	CustomExchange accountApplyExchange() {
		Map<String,Object> map = new HashMap<String,Object>();
		map.put("x-delayed-type", "direct");
		return new CustomExchange(
				accountApplyExchangeName, "x-delayed-message", accountApplyExchangeDurable, false, map);
	}

	@Bean
	public Queue applyQueue() {
		return new Queue(
				accountApplyQueueName, accountApplyQueueDurable);
	}

	@Bean
	Binding bindingDirectApply() {
		return BindingBuilder.bind(applyQueue()).
				to(accountApplyExchange()).with(accountApplyRouteKey).noargs();
	}
}
