package com.sunyard.woopay.service.core;

import com.sunyard.woopay.common.core.util.SpringContextHolder;
import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import com.sunyard.woopay.common.job.annotation.EnableWoopayXxlJob;
import com.sunyard.woopay.common.security.annotation.EnableWoopayResourceServer;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

/**
 * @author pigx archetype
 *         <p>
 *         项目启动类
 */
@EnableWoopaySwagger2
//@EnableWoopayXxlJob
@SpringCloudApplication
@EnableWoopayFeignClients(basePackages ={"com.sunyard.woopay","com.kuye.chydan"} )
@EnableWoopayResourceServer
@Import(SpringContextHolder.class)
@MapperScan(basePackages={"com.sunyard.woopay.data.mapper","com.sunyard.woopay.common.rpc"})
@ComponentScan(basePackages = {"com.sunyard.woopay.service.core","com.sunyard.woopay.common.rpc"})
public class WoopayCoreApplication {
    public static void main(String[] args) {
        System.setProperty("nacos.logging.default.config.enabled","false");
        SpringApplication.run(WoopayCoreApplication.class, args);
    }
}
