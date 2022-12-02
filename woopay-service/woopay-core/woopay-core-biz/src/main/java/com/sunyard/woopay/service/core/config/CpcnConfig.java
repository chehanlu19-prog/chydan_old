package com.sunyard.woopay.service.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author hanlu.che
 * @date 2022/8/25 15:41
 */
@Data
@Component
// comm 为配置文件的根
@ConfigurationProperties(prefix = "cpcn")
public class CpcnConfig {
	private String appIdWxH5;
	private String appIdWx;
	private String platName;
	private String noticeUrl;
}
