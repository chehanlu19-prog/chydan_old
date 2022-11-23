package com.sunyard.woopay.service.report;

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
@EnableWoopayFeignClients(basePackages ={"com.sunyard.woopay","com.kuye.chydan"} )
@EnableWoopayResourceServer
public class WoopayReportApplication {
    public static void main(String[] args) {
        SpringApplication.run(WoopayReportApplication.class, args);
    }
}
