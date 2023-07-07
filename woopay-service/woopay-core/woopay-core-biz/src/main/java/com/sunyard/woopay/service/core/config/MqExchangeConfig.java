package com.sunyard.woopay.service.core.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.CustomExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * @author xin.zh
 * @program: woopay
 * @description: 初始化消息队列
 * @date 2021-03-16 08:59:28
 * @Version 1.0
 */
@Slf4j
@Configuration
@Data
public class MqExchangeConfig {

    /**
     * 交换机名称
     */
    @Value("${mq.config.exchange.name}")
    private String exchangeName;

    /**
     * 交换机是否持久化
     */
    @Value("${mq.config.exchange.durable}")
    private boolean exchangeDurable;

    @Bean(name = "marketExchange")
    public CustomExchange RedPacketExchange() {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("x-delayed-type", "direct");
        return new CustomExchange(
                exchangeName, "x-delayed-message", exchangeDurable, false, map);
    }
}
