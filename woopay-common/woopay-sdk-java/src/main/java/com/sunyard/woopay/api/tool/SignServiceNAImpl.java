package com.sunyard.woopay.api.tool;

import com.sunyard.woopay.api.config.WoopayConfig;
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
@Service("signServiceNA")
public class SignServiceNAImpl implements SignService {

    @Override
    public boolean validateSign(Map<String, String> parameters, String sign, WoopayConfig config) {
        return true;
    }

    @Override
    public String sign(Map<String, String> parameters, WoopayConfig config) {
        return null;
    }
}
