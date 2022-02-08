package com.sunyard.woopay.service.message.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.CustomExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: Rabbitmq配置类
 * @date 2021-03-16 08:59:28
 * @Version 1.0
 */
@Slf4j
@Data
@Configuration
public class MessageNotifyMQConfig {

	/**
	 * 交换机名称
	 */
	@Value("${notify.exchange.name}")
	private String exchangeName;

	/**
	 * 交换机是否持久化
	 */
	@Value("${notify.exchange.durable}")
	private boolean exchangeDurable;

	@Bean
	public CustomExchange sendMessageByChannelExchange() {
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("x-delayed-type", "direct");
		return new CustomExchange(
				exchangeName, "x-delayed-message", exchangeDurable, false, map);
	}
}
