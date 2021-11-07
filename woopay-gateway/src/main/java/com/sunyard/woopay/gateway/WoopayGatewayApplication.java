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

package com.sunyard.woopay.gateway;

import com.sunyard.woopay.common.core.util.SpringContextHolder;
import com.sunyard.woopay.common.gateway.annotation.EnableWoopayDynamicRoute;
import com.sunyard.woopay.common.swagger.annotation.EnableWoopaySwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.Import;

/**
 * @author woopay
 * @date 2018年06月21日 网关应用
 */
@EnableWoopaySwagger2
@EnableWoopayDynamicRoute
@SpringCloudApplication
@Import(SpringContextHolder.class)
public class WoopayGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(WoopayGatewayApplication.class, args);
	}

}
