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
 * @Description: 记账、下账类交易队列
 */
@Slf4j
@Data
@Configuration
public class TradeRabbitConfig {

	/**
	 * 支付记账，轮询队列配置
	 */
	@Value("${account.poll.pay.exchange.name}")
	private String pollPayExchangeName;

	@Value("${account.poll.pay.exchange.durable}")
	private boolean pollPayExchangeDurable;

	@Value("${account.poll.pay.queue.name}")
	private String pollPayQueueName;

	@Value("${account.poll.pay.queue.durable}")
	private boolean pollPayQueueDurable;

	@Value("${account.poll.pay.report.key}")
	private String pollPayRouteKey;

	/*@Bean
	DirectExchange pollPayExchange() {
		return new DirectExchange(pollPayExchangeName, pollPayExchangeDurable,false);
	}
	@Bean
	public Queue pollPayAcctDirectQueue() {
		return new Queue(pollPayQueueName, pollPayQueueDurable);
	}
	@Bean
	Binding bindingDirectPollPay() {
		return BindingBuilder.bind(pollPayAcctDirectQueue()).to(pollPayExchange()).with(pollPayRouteKey);
	}*/

	@Bean
	CustomExchange pollPayExchange() {
		Map<String,Object> map = new HashMap<String,Object>();
		map.put("x-delayed-type", "direct");
		return new CustomExchange(
				pollPayExchangeName, "x-delayed-message", pollPayExchangeDurable, false, map);
	}

	@Bean
	public Queue pollPayAcctDirectQueue() {
		return new Queue(pollPayQueueName, pollPayQueueDurable);
	}

	@Bean
	Binding bindingDirectPollPayAcct() {
		return BindingBuilder.bind(pollPayAcctDirectQueue()).
				to(pollPayExchange()).with(pollPayRouteKey).noargs();
	}

	/**
	 * 退款下账，轮询队列配置
	 */
	@Value("${account.poll.refund.exchange.name}")
	private String pollRefundExchangeName;

	@Value("${account.poll.refund.exchange.durable}")
	private boolean pollRefundExchangeDurable;

	@Value("${account.poll.refund.queue.name}")
	private String pollRefundQueueName;

	@Value("${account.poll.refund.queue.durable}")
	private boolean pollRefundQueueDurable;

	@Value("${account.poll.refund.report.key}")
	private String pollRefundRouteKey;

	/*@Bean
	DirectExchange pollRefundExchange() {
		return new DirectExchange(pollRefundExchangeName, pollPayExchangeDurable,false);
	}

	@Bean
	public Queue pollRefundAcctDirectQueue() {
		return new Queue(pollRefundQueueName, pollRefundQueueDurable);
	}

	@Bean
	Binding bindingDirectPollRefund() {
		return BindingBuilder.bind(pollRefundAcctDirectQueue()).to(pollRefundExchange()).with(pollRefundRouteKey);
	}*/


	@Bean
	CustomExchange pollRefundExchange() {
		Map<String,Object> map = new HashMap<String,Object>();
		map.put("x-delayed-type", "direct");
		return new CustomExchange(
				pollRefundExchangeName, "x-delayed-message", pollPayExchangeDurable, false, map);
	}

	@Bean
	public Queue pollRefundAcctDirectQueue() {
		return new Queue(pollRefundQueueName, pollRefundQueueDurable);
	}

	@Bean
	Binding bindingDirectPollRefundAcct() {
		return BindingBuilder.bind(pollRefundAcctDirectQueue()).
				to(pollRefundExchange()).with(pollRefundRouteKey).noargs();
	}


	/**
	 * 支付记账，补账队列配置
	 */
	@Value("${account.retry.pay.exchange.name}")
	private String retryPayExchangeName;

	@Value("${account.retry.pay.exchange.durable}")
	private boolean retryPayExchangeDurable;

	@Value("${account.retry.pay.queue.name}")
	private String retryPayQueueName;

	@Value("${account.retry.pay.queue.durable}")
	private boolean retryPayQueueDurable;

	@Value("${account.retry.pay.report.key}")
	private String retryPayRouteKey;

	/*@Bean
	DirectExchange retryPayExchange() {
		return new DirectExchange(retryPayExchangeName, retryPayExchangeDurable,false);
	}

	@Bean
	public Queue retryPayAcctDirectQueue() {
		return new Queue(retryPayQueueName, retryPayQueueDurable);
	}

	@Bean
	Binding bindingDirectRetryPay() {
		return BindingBuilder.bind(retryPayAcctDirectQueue()).to(retryPayExchange()).with(retryPayRouteKey);
	}*/

	@Bean
	CustomExchange retryPayExchange() {
		Map<String,Object> map = new HashMap<String,Object>();
		map.put("x-delayed-type", "direct");
		return new CustomExchange(
				retryPayExchangeName, "x-delayed-message", retryPayExchangeDurable, false, map);
	}

	@Bean
	public Queue retryPayAcctDirectQueue() {
		return new Queue(retryPayQueueName, retryPayQueueDurable);
	}

	@Bean
	Binding bindingDirectRretryPayAcct() {
		return BindingBuilder.bind(retryPayAcctDirectQueue()).
				to(retryPayExchange()).with(retryPayRouteKey).noargs();
	}


	/**
	 * 退款下账补账，轮询队列配置
	 */
	@Value("${account.retry.refund.exchange.name}")
	private String retryRefundExchangeName;

	@Value("${account.retry.refund.exchange.durable}")
	private boolean retryRefundExchangeDurable;

	@Value("${account.retry.refund.queue.name}")
	private String retryRefundQueueName;

	@Value("${account.retry.refund.queue.durable}")
	private boolean retryRefundQueueDurable;

	@Value("${account.retry.refund.report.key}")
	private String retryRefundRouteKey;

	/*@Bean
	DirectExchange retryRefundExchange() {
		return new DirectExchange(retryRefundExchangeName, retryRefundExchangeDurable,false);
	}

	@Bean
	public Queue retryRefundAcctDirectQueue() {
		return new Queue(retryRefundQueueName, retryRefundQueueDurable);
	}

	@Bean
	Binding bindingDirectRetryRefund() {
		return BindingBuilder.bind(retryRefundAcctDirectQueue()).to(retryRefundExchange()).with(retryRefundRouteKey);
	}*/

	@Bean
	CustomExchange retryRefundExchange() {
		Map<String,Object> map = new HashMap<String,Object>();
		map.put("x-delayed-type", "direct");
		return new CustomExchange(
				retryRefundExchangeName, "x-delayed-message", retryRefundExchangeDurable, false, map);
	}

	@Bean
	public Queue retryRefundAcctDirectQueue() {
		return new Queue(retryRefundQueueName, retryRefundQueueDurable);
	}

	@Bean
	Binding bindingDirectRetryRefundAcct() {
		return BindingBuilder.bind(retryRefundAcctDirectQueue()).
				to(retryRefundExchange()).with(retryRefundRouteKey).noargs();
	}
}
