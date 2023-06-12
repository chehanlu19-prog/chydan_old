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

package com.sunyard.woopay.common.oss;


import com.sunyard.woopay.common.oss.http.CommOssEndpoint;
import com.sunyard.woopay.common.oss.service.CommOssService;
import com.sunyard.woopay.common.oss.service.CommOssTemplate;
import com.sunyard.woopay.common.oss.service.OssTemplate;
import lombok.AllArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * aws 自动配置类
 *
 * @author woopay
 * @author 858695266
 */
@AllArgsConstructor
@EnableConfigurationProperties({CommOssProperties.class})
public class CommOssAutoConfiguration {

	private final CommOssProperties properties;

	@Bean
	@ConditionalOnMissingBean(OssTemplate.class)
	@ConditionalOnProperty(name = "oss.enable", havingValue = "true", matchIfMissing = true)
	public CommOssTemplate commOssTemplate() {
		return new CommOssTemplate(properties);
	}

	@Bean
	@ConditionalOnProperty(name = "oss.info", havingValue = "true")
	public CommOssEndpoint commOssEndpoint(CommOssTemplate template) {
		return new CommOssEndpoint(template);
	}

	@Bean
	@ConditionalOnProperty(name = "oss.enable", havingValue = "true", matchIfMissing = true)
	public CommOssService commOssService(CommOssTemplate template) {
		return new CommOssService(template, properties);
	}

}
