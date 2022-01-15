package com.sunyard.woopay.common.sign.tool;

import com.sunyard.woopay.common.sign.service.SignService;
import com.sunyard.woopay.common.sign.service.impl.SignServiceMD5Impl;
import com.sunyard.woopay.common.sign.service.impl.SignServiceNAImpl;
import com.sunyard.woopay.common.sign.service.impl.SignServiceRSAImpl;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/11/30 19:58
 */
@Service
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
            case "0":
                signService = new SignServiceNAImpl();
                break;
			case "1" :
			case "2" :
				signService = new SignServiceMD5Impl();
                break;
			case "3":
				signService = new SignServiceRSAImpl();
				break;
            default:
				signService = new SignServiceRSAImpl();
                break;
        }
        signServiceMap.put(signType, signService);
        return signService;
    }


}
