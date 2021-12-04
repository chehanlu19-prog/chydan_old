package com.sunyard.woopay.common.security.service;


import com.sunyard.woopay.common.security.dto.SignKeys;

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
    boolean validateSign(Map<String, String> parameters, SignKeys keys);

    /**
     * 签名
     *
     * @param parameters
     * @param keys
     * @return
     */
    String sign(Map<String, String> parameters, SignKeys keys);

    default String packSignData(Map<String, String> parameters) {
        return null;
    }
}
