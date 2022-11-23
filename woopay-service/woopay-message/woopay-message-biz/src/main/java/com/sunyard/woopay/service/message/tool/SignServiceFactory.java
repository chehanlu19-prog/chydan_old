package com.sunyard.woopay.service.message.tool;


import com.sunyard.woopay.service.message.service.SignService;
import com.sunyard.woopay.service.message.service.impl.SignServiceMD5HasSignKeyImpl;
import com.sunyard.woopay.service.message.service.impl.SignServiceMD5NoSignKeyImpl;
import com.sunyard.woopay.service.message.service.impl.SignServiceRSAImpl;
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
			case "1" :
				signService = new SignServiceMD5NoSignKeyImpl();
				break;
			case "2" :
				signService = new SignServiceMD5HasSignKeyImpl();
                break;
			case "3":
				signService = new SignServiceRSAImpl();
				break;
            default:
				signService = null;
                break;
        }
        signServiceMap.put(signType, signService);
        return signService;
    }


}
