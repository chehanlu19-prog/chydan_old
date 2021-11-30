package com.sunyard.woopay.common.security.service;

import java.util.Map;

/**
 * 加解密服务
 */
public interface SecurityService {
    /**
     * 加密
     *
     * @param plaintext
     * @return
     */
    String encrypt(String plaintext, Map<String, String> keys) throws Exception;

    /**
     * 解密
     *
     * @param ciphertext
     * @return
     */
    String decrypt(String ciphertext, Map<String, String> keys);
}
