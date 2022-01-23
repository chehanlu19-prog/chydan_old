package com.sunyard.woopay.credit;

import com.sunyard.woopay.common.core.util.SpringContextHolder;
import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import com.sunyard.woopay.common.job.annotation.EnableWoopayXxlJob;
import com.sunyard.woopay.common.mq.servcie.impl.RabbitServiceImpl;
import com.sunyard.woopay.common.security.annotation.EnableWoopayResourceServer;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.Import;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author pigx archetype
 *         <p>
 *         项目启动类
 */
@EnableWoopayXxlJob
@EnableWoopaySwagger2
@SpringCloudApplication
@EnableWoopayFeignClients
@EnableWoopayResourceServer
@EnableTransactionManagement
@EnableRetry
@Import({SpringContextHolder.class,RabbitServiceImpl.class})
public class WoopayCreditApplication {
    public static void main(String[] args) {
        System.setProperty("nacos.logging.default.config.enabled","false");
        SpringApplication.run(WoopayCreditApplication.class, args);
    }
}
