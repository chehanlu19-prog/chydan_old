package com.sunyard.woopay.exchange.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @description:小程序后端
 * @author: li.xiang
 * @create: 2023/02/21 16:54
 **/
@Data
@Component
@ConfigurationProperties(prefix = "freepay")
public class FreePayConfig {

	private String appKey;

	private String appSecret;

	private String aesIV;

}
