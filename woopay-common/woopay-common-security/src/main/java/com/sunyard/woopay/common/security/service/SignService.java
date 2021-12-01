package com.sunyard.woopay.common.security.service;


import java.util.Map;

/**
 * @Description 签名服务
 * @Author zhangxin
 * @Date 2020/3/31 16:44
 * @Version 1.0
 */
public interface SignService {

    /**
     * 验证签名
     *
     * @param parameters
     * @param keys
     * @return
     */
    boolean validateSign(Map<String, String> parameters, Map<String, String> keys);

    /**
     * 签名
     *
     * @param parameters
     * @param keys
     * @return
     */
    String sign(Map<String, String> parameters, Map<String, String> keys);
}
