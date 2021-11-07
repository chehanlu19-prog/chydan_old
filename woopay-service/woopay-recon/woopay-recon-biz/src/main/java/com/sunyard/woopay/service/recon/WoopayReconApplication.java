package com.sunyard.woopay.service.recon;

import com.sunyard.woopay.common.core.util.SpringContextHolder;
import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import com.sunyard.woopay.common.security.annotation.EnableWoopayResourceServer;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * @author pigx archetype
 *         <p>
 *         项目启动类
 */
@EnableAsync
@EnableWoopaySwagger2
@EnableWoopayFeignClients
@EnableWoopayResourceServer
@Import(SpringContextHolder.class)
@SpringCloudApplication
public class WoopayReconApplication {
    public static void main(String[] args) {
        SpringApplication.run(WoopayReconApplication.class, args);
    }
}
