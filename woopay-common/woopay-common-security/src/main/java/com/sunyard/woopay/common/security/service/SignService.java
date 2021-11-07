package com.sunyard.woopay.common.security.service;


import cn.hutool.json.JSONObject;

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
     * @param request
     * @param signKey
     * @param publicKey
     * @return
     */
    boolean validateSign(JSONObject request, String signKey, String publicKey);


    /**
     * 应答签名
     *
     * @param response
     * @param signKey
     * @return
     */
    /**
     * 应答签名
     *
     * @param response
     * @param signKey
     * @param sysPriKey
     * @return
     */
    String signResponse(JSONObject response, String signKey, String sysPriKey);

    /**
     * 通知签名
     *
     * @param request
     * @param signKey
     * @param sysPriKey
     * @return
     */
    String signRequest(JSONObject request, String signKey, String sysPriKey);
}
