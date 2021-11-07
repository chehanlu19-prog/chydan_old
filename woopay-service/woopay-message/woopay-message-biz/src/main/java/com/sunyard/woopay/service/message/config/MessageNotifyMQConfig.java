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
     * 消息通知交换机名称
     */
    @Value("${notify.exchange.name}")
    private String notifyExchangeName;

    /**
     * 消息通知交换机是否持久化
     */
    @Value("${notify.exchange.durable}")
    private boolean notifyExchangeDurable;

    /**
     * 交换机类型
     */
    @Value("${notify.exchange.type}")
    private String notifyExchangeType;

    /**
     * 是否自动删除
     */
    @Value("${notify.exchange.auto_delete}")
    private boolean notifyExchangeAutoDelete;

    /**
     * 消息通知队列名
     */
    @Value("${notify.queue.name}")
    private String notifyQueueName;

    /**
     * 消息通知队列是否持久化
     */
    @Value("${notify.queue.durable}")
    private boolean notifyQueueDurable;

    /**
     * 消息通知队列与交换机绑定的key
     */
    @Value("${notify.report.key}")
    private String notifyRouteKey;

    /**
     * 订单信息存放别队列
     *
     * @return
     */
    @Bean
    @Primary
    public Queue notifyQueue() {
        log.info("rabbitmq 开始加载持久化队列！");
        // 队列的持久化
        return new Queue(this.notifyQueueName, this.notifyQueueDurable);
    }

    /**
     * Direct交换机
     *
     * @return
     */
    @Bean
    @Primary
    CustomExchange notifyExchange() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-delayed-type", "direct");
        // 属性参数 交换机名称 交换机类型 是否持久化 是否自动删除 配置参数
        return new CustomExchange(this.notifyExchangeName, this.notifyExchangeType, this.notifyExchangeDurable, this.notifyExchangeAutoDelete, args);
    }

    /**
     * 将队列和交换机绑定
     *
     * @return
     */
    @Bean
    Binding bindingDirect() {
        return BindingBuilder.bind(notifyQueue()).to(notifyExchange()).with(this.notifyRouteKey).noargs();
    }
}
