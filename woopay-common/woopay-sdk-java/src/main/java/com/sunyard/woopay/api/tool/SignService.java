package com.sunyard.woopay.api.tool;


import com.sunyard.woopay.api.config.WoopayConfig;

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
     * @param config
     * @return
     */
    boolean validateSign(Map<String, String> parameters, WoopayConfig config);

    /**
     * 签名
     *
     * @param parameters
     * @param config
     * @return
     */
    String sign(Map<String, String> parameters, WoopayConfig config);
}
