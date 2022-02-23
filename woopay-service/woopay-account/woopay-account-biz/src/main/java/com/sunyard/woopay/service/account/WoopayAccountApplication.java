package com.sunyard.woopay.service.account;

import com.sunyard.woopay.common.core.util.SpringContextHolder;
import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import com.sunyard.woopay.common.job.annotation.EnableWoopayXxlJob;
import com.sunyard.woopay.common.security.annotation.EnableWoopayResourceServer;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author pigx archetype
 * 账户管理服务启动类
 */
@EnableAsync
//@EnableWoopayXxlJob
@EnableScheduling
@EnableWoopaySwagger2
@SpringCloudApplication
@EnableWoopayFeignClients
@EnableWoopayResourceServer
@EnableTransactionManagement
@MapperScan(basePackages={"com.sunyard.woopay.data.mapper"})
@Import(SpringContextHolder.class)
public class WoopayAccountApplication {
    public static void main(String[] args) {
        System.setProperty("nacos.logging.default.config.enabled","false");
        SpringApplication.run(WoopayAccountApplication.class, args);
    }
}
