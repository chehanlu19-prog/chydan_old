/*
 *
 *      Copyright (c) 2018-2025, woopay All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the pig4cloud.com developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: woopay
 *
 */

package com.sunyard.woopay.auth;

import com.sunyard.woopay.common.feign.annotation.EnableWoopayFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author woopay
 * @date 2020-02-08 认证授权中心
 */
@EnableWoopayFeignClients(basePackages ={"com.sunyard.woopay","com.kuye.chydan"} )
@EnableDiscoveryClient
@SpringBootApplication
public class WoopayAuthApplication {

	public static void main(String[] args) {
		System.setProperty("nacos.logging.default.config.enabled","false");
		SpringApplication.run(WoopayAuthApplication.class, args);
	}

}
