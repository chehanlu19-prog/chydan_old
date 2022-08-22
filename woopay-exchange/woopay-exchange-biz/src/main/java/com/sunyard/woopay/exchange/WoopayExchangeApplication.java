package com.sunyard.woopay.exchange;

import com.sunyard.woopay.common.core.annotation.IgnoreScan;
import com.sunyard.woopay.common.core.util.SpringContextHolder;
import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import com.sunyard.woopay.common.security.annotation.EnableWoopayResourceServer;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * @author pigx archetype
 *         <p>
 *         项目启动类
 */
@EnableAsync
@EnableWoopaySwagger2
@SpringCloudApplication
@EnableWoopayFeignClients(basePackages ={"com.sunyard.woopay","com.kuye.chydan"} )
@EnableWoopayResourceServer
@Import(SpringContextHolder.class)
@ComponentScan(excludeFilters = {@ComponentScan.Filter(type = FilterType.ANNOTATION, classes = IgnoreScan.class)})
public class WoopayExchangeApplication {
    public static void main(String[] args) {
        System.setProperty("nacos.logging.default.config.enabled","false");
        SpringApplication.run(WoopayExchangeApplication.class, args);
    }
}
