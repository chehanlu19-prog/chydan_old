package com.sunyard.woopay.common.security.service.Impl;

import com.sunyard.woopay.common.security.service.SecurityService;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author Nemo
 * @description base64加解密
 * @createTime 2021/11/30 9:54
 */
@Service("securityServiceNA")
public class SecurityServiceNAImpl implements SecurityService {
    @Override
    public String encrypt(String plaintext, Map<String, String> keys) throws Exception {
        return plaintext;
    }

    @Override
    public String decrypt(String ciphertext, Map<String, String> keys) {
        return ciphertext;
    }
}
