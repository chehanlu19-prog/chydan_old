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
 * @Description: TODO
 */
@Slf4j
@Data
@Configuration
public class ResultRabbitConfig {

	/**
	 * 退款下账结果通知队列
	 */
	@Value("${account.refund.exchange.name}")
	private String accountRrefundExchangeName;

	@Value("${account.refund.exchange.durable}")
	private boolean accountRrefundExchangeDurable;

	@Value("${account.refund.queue.name}")
	private String accountRefundQueueName;

	@Value("${account.refund.queue.durable}")
	private boolean accountRefundQueueDurable;

	@Value("${account.refund.report.key}")
	private String accountRefundRouteKey;

	/*@Bean
	DirectExchange accountRrefundExchange() {
		return new DirectExchange(accountRrefundExchangeName, accountRrefundExchangeDurable,false);
	}*/

	/*@Bean
	Binding bindingDirectRefund() {
		return BindingBuilder.bind(refundDirectQueue()).to(accountRefundExchange()).with(accountRefundRouteKey);
	}*/

	@Bean
	CustomExchange accountRefundExchange() {
		Map<String,Object> map = new HashMap<String,Object>();
		map.put("x-delayed-type", "direct");
		return new CustomExchange(
				accountRrefundExchangeName, "x-delayed-message", accountRrefundExchangeDurable, false, map);
	}

	@Bean
	public Queue refundDirectQueue() {
		return new Queue(accountRefundQueueName, accountRefundQueueDurable);
	}

	@Bean
	Binding bindingDirectRefund() {
		return BindingBuilder.bind(refundDirectQueue()).
				to(accountRefundExchange()).with(accountRefundRouteKey).noargs();
	}


	/**
	 * 支付记账结果通知队列
	 */
	@Value("${account.payment.exchange.name}")
	private String accountPaymentExchangeName;

	@Value("${account.payment.exchange.durable}")
	private boolean accountPaymentExchangeDurable;

	@Value("${account.payment.queue.name}")
	private String accountPaymentQueueName;

	@Value("${account.payment.queue.durable}")
	private boolean accountPaymentQueueDurable;

	@Value("${account.payment.report.key}")
	private String accountPaymentRouteKey;



	@Bean
	CustomExchange accountPaymentExchange() {
		Map<String,Object> map = new HashMap<String,Object>();
		map.put("x-delayed-type", "direct");
		return new CustomExchange(
				accountPaymentExchangeName, "x-delayed-message", accountPaymentExchangeDurable, false, map);
	}

	@Bean
	public Queue paymentDirectQueue() {
		return new Queue(accountPaymentQueueName, accountPaymentQueueDurable);
	}

	@Bean
	Binding bindingDirectPayment() {
		return BindingBuilder.bind(paymentDirectQueue()).
				to(accountPaymentExchange()).with(accountPaymentRouteKey).noargs();
	}

	/*@Bean
	DirectExchange accountPaymentExchange() {
		return new DirectExchange(accountPaymentExchangeName, accountPaymentExchangeDurable,false);
	}*/

	/*@Bean
	Binding bindingDirectPayment() {
		return BindingBuilder.bind(paymentDirectQueue()).to(accountPaymentExchange()).with(accountPaymentRouteKey);
	}*/
}
