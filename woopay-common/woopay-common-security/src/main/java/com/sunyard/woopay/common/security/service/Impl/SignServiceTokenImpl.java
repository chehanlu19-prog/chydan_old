package com.sunyard.woopay.common.security.service.Impl;

import com.sunyard.woopay.common.security.dto.SignKeys;
import com.sunyard.woopay.common.security.service.SignService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Description 签名服务实现
 * @Author zhangxin
 * @Date 2020/3/31 16:47
 * @Version 1.0
 */
@Slf4j
@Service("signServiceTOKEN")
public class SignServiceTokenImpl implements SignService {

    @Override
    public boolean validateSign(Map<String, String> parameters, String token, SignKeys keys) {
        return false;
    }

    @Override
    public String sign(Map<String, String> parameters, SignKeys keys) {
        return null;
    }
}
