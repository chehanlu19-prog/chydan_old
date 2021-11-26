/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */

package com.sunyard.woopay.daemon.elastic;

import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import com.sunyard.woopay.common.job.annotation.EnableWoopayXxlJob;
import com.sunyard.woopay.common.security.annotation.EnableWoopayResourceServer;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author woopay
 * @date 2018/7/24 分布式任务调度模块
 */
@EnableWoopayXxlJob
@EnableWoopaySwagger2
@EnableWoopayFeignClients
@EnableWoopayResourceServer
@EnableDiscoveryClient
@SpringBootApplication
public class WoopayDaemonElasticJobApplication {

	public static void main(String[] args) {
		SpringApplication.run(WoopayDaemonElasticJobApplication.class, args);
	}

}
