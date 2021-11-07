package com.sunyard.woopay.service.recon.rabbitmq.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/14 0014 10:18
 * @Description: 对账队列配置
 */
@Slf4j
@Data
@Configuration
public class BoaRabbitConfig {

	@Value("${recon.exchange.name}")
	private String boaExchangeName;

	@Value("${recon.exchange.durable}")
	private boolean boaExchangeDurable;

	@Value("${recon.queue.name}")
	private String boaQueueName;

	@Value("${recon.queue.durable}")
	private boolean boaQueueDurable;

	@Value("${recon.report.key}")
	private String boaRouteKey;

	@Bean
	DirectExchange boaExchange() {
		return new DirectExchange(boaExchangeName, boaExchangeDurable,false);
	}
	@Bean
	public Queue boaDirectQueue() {
		return new Queue(boaQueueName, boaQueueDurable);
	}
	@Bean
	Binding bindingDirectPollPay() {
		return BindingBuilder.bind(boaDirectQueue()).to(boaExchange()).with(boaRouteKey);
	}
}
