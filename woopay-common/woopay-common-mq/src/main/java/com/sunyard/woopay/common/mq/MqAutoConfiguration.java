/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */

package com.sunyard.woopay.common.mq;

import com.sunyard.woopay.common.mq.servcie.RabbitService;
import com.sunyard.woopay.common.mq.servcie.impl.RabbitServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * aws 自动配置类
 *
 * @author woopay
 * @author 858695266
 */
@AllArgsConstructor
@EnableAutoConfiguration
@Configuration
public class MqAutoConfiguration {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Bean
    public RabbitService rabbitService() {
        return new RabbitServiceImpl(rabbitTemplate);
    }

}
