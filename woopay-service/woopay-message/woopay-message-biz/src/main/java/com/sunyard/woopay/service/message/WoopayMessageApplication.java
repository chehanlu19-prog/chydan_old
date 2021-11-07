package com.sunyard.woopay.service.message;

import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import com.sunyard.woopay.common.security.annotation.EnableWoopayResourceServer;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;

/**
 * @author pigx archetype
 *         <p>
 *         项目启动类
 */
@EnableWoopaySwagger2
@SpringCloudApplication
@EnableWoopayFeignClients
@EnableWoopayResourceServer
public class WoopayMessageApplication {
    public static void main(String[] args) {
        SpringApplication.run(WoopayMessageApplication.class, args);
    }
}
