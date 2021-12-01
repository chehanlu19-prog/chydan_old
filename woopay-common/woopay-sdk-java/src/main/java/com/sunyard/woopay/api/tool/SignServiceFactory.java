package com.sunyard.woopay.api.tool;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/11/30 19:58
 */
public class SignServiceFactory {

    private static Map<String, SignService> signServiceMap = new HashMap<>();

    /**
     * 获取签名处理服务
     * @param signType
     * @return
     */
    public static SignService getService(String signType) {
        SignService signService = signServiceMap.get(signType);
        if (signService != null) {
            return signService;
        }
        switch (signType) {
            case "NA":
                signService = new SignServiceNAImpl();
                break;
            case "MD5":
                signService = new SignServiceMD5Impl();
                break;
            default:
                signService = new SignServiceMD5Impl();
                break;
        }
        signServiceMap.put(signType, signService);
        return signService;
    }


}
