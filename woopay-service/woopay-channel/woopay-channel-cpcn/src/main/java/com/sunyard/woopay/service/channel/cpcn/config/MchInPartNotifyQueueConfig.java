package com.sunyard.woopay.service.channel.cpcn.config;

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
 * @author xin.zh
 * @program: woopay
 * @description: 初始化消息队列-商户进件
 * @date 2021-03-16 08:59:28
 * @Version 1.0
 */
@Slf4j
@Configuration
@Data
public class MchInPartNotifyQueueConfig {

    @Autowired
    private CustomExchange customExchange;

    /**
     * 队列名
     */
    @Value("${mq.config.mch_in_part_notify.queue.name}")
    private String name;
    /**
     * 是否持久化队列
     */
    @Value("${mq.config.mch_in_part_notify.queue.durable}")
    private boolean durable;

    /**
     * 绑定路由key
     */
    @Value("${mq.config.mch_in_part_notify.queue.routeKey}")
    private String routeKey;

    @Bean
    public Queue mchInPartNotifyQueue() {
        return new Queue(name, durable);
    }

    @Bean
    Binding mchInPartResultByChannelExchangeAndRoute() {
        return BindingBuilder.bind(mchInPartNotifyQueue()).
                to(customExchange).with(routeKey).noargs();
    }
}
