package com.sunyard.woopay.service.payment;

import com.sunyard.woopay.common.core.util.SpringContextHolder;
import com.sunyard.woopay.common.datasource.annotation.EnableDynamicDataSource;
import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import com.sunyard.woopay.common.security.annotation.EnableWoopayResourceServer;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.Import;

/**
 * @author pigx archetype
 *         <p>
 *         项目启动类
 */
@EnableDynamicDataSource
@EnableWoopaySwagger2
@SpringCloudApplication
@EnableWoopayFeignClients
@EnableWoopayResourceServer
@Import(SpringContextHolder.class)
public class WoopayServiceBaseApplication {
    public static void main(String[] args) {
        SpringApplication.run(WoopayServiceBaseApplication.class, args);
    }
}
