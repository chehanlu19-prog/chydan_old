package com.sunyard.woopay.service.channel.cpcn;

import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import com.sunyard.woopay.common.mq.servcie.impl.RabbitServiceImpl;
import com.sunyard.woopay.common.security.annotation.EnableWoopayResourceServer;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * @author Nemo
 * @description
 * @createTime 2021/7/1 14:16
 */
@EnableAsync
@EnableWoopaySwagger2
@SpringCloudApplication
@EnableWoopayFeignClients
@EnableWoopayResourceServer
@Import(RabbitServiceImpl.class)
public class WoopayChannelCpcnApplication {
    public static void main(String[] args) {
        System.setProperty("nacos.logging.default.config.enabled","false");
        SpringApplication.run(WoopayChannelCpcnApplication.class, args);
    }
}
