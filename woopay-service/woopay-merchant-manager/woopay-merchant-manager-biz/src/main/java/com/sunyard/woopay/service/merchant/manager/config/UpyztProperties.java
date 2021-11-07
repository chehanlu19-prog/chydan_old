package com.sunyard.woopay.service.merchant.manager.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author yf.zhao
 * @version 1.0
 * @since 2020/8/27
 */
@Data
@ConfigurationProperties
//@Component
public class UpyztProperties {

    /**
     * 平台商户 Id
     */
    @Value("${upyzt.root-mch-id}")
    private String rootMchId;

    /**
     * 加密公钥
     */
    @Value("${upyzt.encrypt-public-key}")
    private String encryptPublicKey;

    /**
     * 加签私钥
     */
    @Value("${upyzt.sign-private-key}")
    private String signPrivateKey;

    /**
     * 验签公钥
     */
    @Value("${upyzt.verify-public-key}")
    private String verifyPublicKey;

    /**
     * 接口地址
     */
    @Value("${upyzt.api-base}")
    private String apiBase;
}
