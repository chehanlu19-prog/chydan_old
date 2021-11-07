package com.sunyard.woopay.api.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author zhangxin
 * @description
 * @createTime 2021/3/26 9:27
 */
@Data
@ConfigurationProperties
public class WoopayConfig {

    /**
     * 接口版本
     */
    private String apiVersion;

    /**
     * 业务系统编号
     */
    private String bizSysId;

    /**
     * 通讯协议
     */
    private String protocol;

    /**
     * 签名类型
     */
    private String signType;

    /**
     * 我方公钥
     */
    private String myPublicKey;

    /**
     * 我方私钥
     */
    private String myPrivateKey;


    /**
     * 服务方公钥
     */
    private String servicePublicKey;

    /**
     * api地址
     */
    private String serviceAddress;
}
