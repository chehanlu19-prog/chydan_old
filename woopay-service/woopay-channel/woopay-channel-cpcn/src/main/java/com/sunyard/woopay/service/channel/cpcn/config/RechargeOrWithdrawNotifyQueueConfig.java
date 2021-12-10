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
 * @description: 初始化消息队列-充值/提现通知
 * @date 2021-03-16 08:59:28
 * @Version 1.0
 */
@Slf4j
@Configuration
@Data
public class RechargeOrWithdrawNotifyQueueConfig {

    @Autowired
    private CustomExchange customExchange;

    /**
     * 队列名
     */
    @Value("${mq.config.recharge_withdraw_notify.queue.name}")
    private String name;
    /**
     * 是否持久化队列
     */
    @Value("${mq.config.recharge_withdraw_notify.queue.durable}")
    private boolean durable;

    /**
     * 绑定路由key
     */
    @Value("${mq.config.recharge_withdraw_notify.queue.routeKey}")
    private String routeKey;

    @Bean
    public Queue rechargeOrWithdrawNotifyQueue() {
        return new Queue(name, durable);
    }

    @Bean
    Binding rechargeOrWithdrawResultByChannelExchangeAndRoute() {
        return BindingBuilder.bind(rechargeOrWithdrawNotifyQueue()).
                to(customExchange).with(routeKey).noargs();
    }
}
