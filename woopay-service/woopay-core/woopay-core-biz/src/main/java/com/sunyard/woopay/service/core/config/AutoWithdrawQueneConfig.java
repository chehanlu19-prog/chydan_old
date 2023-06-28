package com.sunyard.woopay.service.core.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.CustomExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * @version 1.0
 * @Description 自动提现队列
 * @Author hwx
 * @Date 2023/06/28 10:55:51
 */
@Slf4j
@Configuration
@Data
public class AutoWithdrawQueneConfig {

	@Autowired
	private CustomExchange customExchange;

	/**
	 * 队列名
	 */
	@Value("${mq.config.auto_withdraw.queue.name}")
	private String name;
	/**
	 * 是否持久化队列
	 */
	@Value("${mq.config.auto_withdraw.queue.durable}")
	private boolean durable;

	/**
	 * 绑定路由key
	 */
	@Value("${mq.config.auto_withdraw.queue.routeKey}")
	private String routeKey;

	/**
	 * 绑定路由key
	 */
	@Value("${mq.config.auto_withdraw.queue.delayTime}")
	private int delayTime;

	@Bean
	public Queue autoWithdrawQuene() {
		return new Queue(name, durable);
	}

	@Bean
	Binding AutoWithdrawSendExchangeAndRoute() {
		return BindingBuilder.bind(autoWithdrawQuene()).
				to(customExchange).with(routeKey).noargs();
	}
}
