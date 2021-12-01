package com.sunyard.woopay.common.security.service.Impl;

import com.sunyard.woopay.common.security.service.SecurityService;
import org.apache.commons.codec.binary.Base64;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author Nemo
 * @description base64加解密
 * @createTime 2021/11/30 9:54
 */
@Service("securityServiceBASE64")
public class SecurityServiceBase64Impl implements SecurityService {
    @Override
    public String encrypt(String plaintext, Map<String, String> keys) throws Exception {
        return Base64.encodeBase64String(plaintext.getBytes("UTF8"));
    }

    @Override
    public String decrypt(String ciphertext, Map<String, String> keys) {
        return new String(Base64.decodeBase64(ciphertext));
    }
}
