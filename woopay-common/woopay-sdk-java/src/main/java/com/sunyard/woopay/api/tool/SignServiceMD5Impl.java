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
@Service("signServiceMD5")
public class SignServiceMD5Impl implements SignService {

    @Override
    public boolean validateSign(Map<String, String> parameters, WoopayConfig config) {
        return false;
    }

    @Override
    public String sign(Map<String, String> parameters, WoopayConfig config) {
        return null;
    }
}
