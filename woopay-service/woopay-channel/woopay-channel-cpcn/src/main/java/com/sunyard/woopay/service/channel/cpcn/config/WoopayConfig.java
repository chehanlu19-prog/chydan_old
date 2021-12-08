package com.sunyard.woopay.service.channel.cpcn.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

/**
 * @author zhangxin
 * @description
 * @createTime 2021/3/26 9:27
 */
@Data
@Component
@PropertySource(value = {"classpath:zj-b2c.properties"})
@ConfigurationProperties
public class WoopayConfig {

    /**
     * 签名算法
     */
    private String signatureAlgorithm;

    /**
     * 加密类型
     */
    private String encryptType;

    private String isDgEnv;

	/**
	 * 确权方式
	 */
	private String acceptanceConfirmType;

    /**
     * 我方证书路径
     */
    private String myFileName;

    /**
     * 机构编号
     */
    private String institutionID;

    /**
     * 我方证书密钥
     */
    private String myPassword;

    /**
     * 证书目录
     */
    private String paymentConfigPath;

    /**
     * 中金证书
     */
    private String paymentFileName;

    /**
     * 接口1
     */
    private String interfaceI;

    /**
     * 接口2
     */
    private String interfaceII;

    /**
     * 对账单下载接口
     */
    private String interface4File;

    /**
     * 对账单下载目录
     */
    private String zipBillPath;

    /**
     * 对账单文件解压目录
     */
    private String unzipBillPath;

    @Override
    public String toString() {
        return "WoopayConfig{" +
                ", institutionID='" + institutionID + '\'' +
                ", myFileName='" + myFileName + '\'' +
                ", myPassword='" + myPassword + '\'' +
                ", paymentFileName='" + paymentFileName + '\'' +
                ", interfaceI='" + interfaceI + '\'' +
                ", interfaceII='" + interfaceII + '\'' +
                ", interface4File='" + interface4File + '\'' +
                ", zipBillPath='" + zipBillPath + '\'' +
                ", unzipBillPath='" + unzipBillPath + '\'' +
				", acceptanceConfirmType='"+ acceptanceConfirmType + '\'' +
                '}';
    }
}
