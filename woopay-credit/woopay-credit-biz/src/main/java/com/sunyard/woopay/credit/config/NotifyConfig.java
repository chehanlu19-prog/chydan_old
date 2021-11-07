package com.sunyard.woopay.credit.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author hongfu
 * @description
 * @createTime 2021/3/26 9:27
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "config")
public class NotifyConfig {
    /**
     * api地址
     */
    private String notifyUrl;
}
