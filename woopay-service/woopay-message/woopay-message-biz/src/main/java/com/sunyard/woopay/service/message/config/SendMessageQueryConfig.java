package com.sunyard.woopay.service.message.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.CustomExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author wd
 * @program: woopay
 * @description: 发送消息队列配置
 * @date 2022-01-12 19:23:14
 * @Version 1.0
 */
@Slf4j
@Configuration
@Data
public class SendMessageQueryConfig {

	@Autowired
	private CustomExchange customExchange;

	/**
	 * 队列名
	 */
	@Value("${notify.queue.name}")
	private String name;
	/**
	 * 是否持久化队列
	 */
	@Value("${notify.queue.durable}")
	private boolean durable;

	/**
	 * 绑定路由key
	 */
	@Value("${notify.route.key}")
	private String routeKey;

	@Bean
	public Queue sendNotifyQueue() {
		return new Queue(name, durable);
	}

	@Bean
	Binding sendMessageByChannelExchangeAndRoute() {
		return BindingBuilder.bind(sendNotifyQueue()).
				to(customExchange).with(routeKey).noargs();
	}

}
