package com.sunyard.woopay.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description Api 统一请求基类
 * @Author : diao.w
 * @Date : 2021/1/19 11:10
 * @Version : 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WoopayRequest<T extends WoopayRequestContent> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 版本号
     */
    private String version;

    /**
     * 签名方式
     */
    private String signType;

    /**
     * 签名串
     */
    private String sign;

    /**
     * 请求日期
     */
    private String reqDate;

    /**
     * 请求时间
     */
    private String reqTime;


    /**
     * 源类型
     */
    private String sourceType;

    /**
     *
     */
    private String sourceId;

    /**
     * 交易码
     */
    private String transCode;

    /**
     * 报文体密文
     */
    private String bizContent;
}
