package com.sunyard.woopay.service.account;

import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import com.sunyard.woopay.common.security.annotation.EnableWoopayResourceServer;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author pigx archetype
 * 账户管理服务启动类
 */
@EnableScheduling
@EnableAsync
@EnableWoopaySwagger2
@SpringCloudApplication
@EnableWoopayFeignClients
@EnableWoopayResourceServer
public class WoopayAccountApplication {
    public static void main(String[] args) {
        SpringApplication.run(WoopayAccountApplication.class, args);
    }
}
