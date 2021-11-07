package com.sunyard.woopay.test.config;

import com.sunyard.woopay.api.DefaultWoopayClient;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.config.WoopayConfig;
import lombok.AllArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/3/29 17:35
 */
@Component
@AllArgsConstructor
@EnableConfigurationProperties({WoopayConfig.class})
public class TestConfig {

    private final WoopayConfig woopayConfig;

    @Bean
    public WoopayClient woopayClient(){
        return new DefaultWoopayClient(woopayConfig);
    }

}
