package com.sunyard.woopay.service.order;

import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import com.sunyard.woopay.common.job.annotation.EnableWoopayXxlJob;
import com.sunyard.woopay.common.mq.servcie.impl.RabbitServiceImpl;
import com.sunyard.woopay.common.security.annotation.EnableWoopayResourceServer;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author pigx archetype
 *         <p>
 *         订单服务项目启动类
 */
//@EnableWoopayXxlJob
@EnableWoopaySwagger2
@SpringCloudApplication
@EnableWoopayFeignClients
@EnableWoopayResourceServer
@EnableTransactionManagement
@ServletComponentScan
@MapperScan(basePackages = {"com.sunyard.woopay.data.mapper"})
@Import(RabbitServiceImpl.class)
@EnableAsync
public class WoopayOrderApplication {
    public static void main(String[] args) {
        System.setProperty("nacos.logging.default.config.enabled","false");
        SpringApplication.run(WoopayOrderApplication.class, args);
    }
}
