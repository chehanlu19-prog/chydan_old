package com.sunyard.woopay.service.recon;

import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import com.sunyard.woopay.common.job.annotation.EnableWoopayXxlJob;
import com.sunyard.woopay.common.security.annotation.EnableWoopayResourceServer;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author pigx archetype
 *         <p>
 *         项目启动类
 */
@EnableAsync
@EnableWoopayXxlJob
@EnableWoopaySwagger2
@SpringCloudApplication
@EnableWoopayFeignClients(basePackages ={"com.sunyard.woopay","com.kuye.chydan"} )
@EnableWoopayResourceServer
@EnableTransactionManagement
@MapperScan(basePackages = {"com.sunyard.woopay.data.mapper"})
public class WoopayReconApplication {
    public static void main(String[] args) {
        System.setProperty("nacos.logging.default.config.enabled","false");
        SpringApplication.run(WoopayReconApplication.class, args);
    }
}
