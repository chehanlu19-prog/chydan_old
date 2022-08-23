package com.sunyard.woopay.service.message;

import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import com.sunyard.woopay.common.job.annotation.EnableWoopayXxlJob;
import com.sunyard.woopay.common.security.annotation.EnableWoopayResourceServer;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import com.sunyard.woopay.service.message.rabbitMq.servcie.impl.RabbitServiceImpl;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

/**
 * @author pigx archetype
 *         <p>
 *         项目启动类
 */
@EnableWoopayXxlJob
@EnableWoopaySwagger2
@EnableWoopayFeignClients(basePackages ={"com.sunyard.woopay","com.kuye.chydan"} )
@EnableWoopayResourceServer
@ServletComponentScan
@MapperScan("com.sunyard.woopay.service.message.mapper")
@ComponentScan("com.sunyard.woopay.service.message")
@Import(RabbitServiceImpl.class)
public class WoopayMessageApplication {
    public static void main(String[] args) {
        System.setProperty("nacos.logging.default.config.enabled","false");
        SpringApplication.run(WoopayMessageApplication.class, args);
    }
}
