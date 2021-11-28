package com.sunyard.woopay.daemon.quartz;

import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import com.sunyard.woopay.common.security.annotation.EnableWoopayResourceServer;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author frwcloud
 * @date 2019/01/23 定时任务模块
 */
@EnableWoopaySwagger2
@EnableWoopayFeignClients
@EnableWoopayResourceServer
@EnableDiscoveryClient
@SpringBootApplication
public class WoopayDaemonQuartzApplication {

	public static void main(String[] args) {
		SpringApplication.run(WoopayDaemonQuartzApplication.class, args);
	}

}
