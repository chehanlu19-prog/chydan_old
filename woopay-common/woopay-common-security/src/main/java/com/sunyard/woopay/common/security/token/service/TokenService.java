package com.sunyard.woopay.common.security.token.service;


import com.sunyard.woopay.common.security.token.dto.TokenBaseInfo;
import com.sunyard.woopay.common.security.token.dto.TokenInfo;
import com.sunyard.woopay.common.security.token.dto.TokenUserInfo;

/**
 * @Description 身份识别服务
 * @Author : diao.w
 * @Date : 2021/1/28 15:46
 * @Version : 1.0
 */
public interface TokenService {

    /**
     * 使用用户token信息签名
     *
     * @param tokenBaseInfo
     * @return
     */
    String sign(TokenBaseInfo tokenBaseInfo);

    /**
     * 验证并更新token
     *
     * @param tokenInfo
     * @return
     */
    TokenUserInfo verify(TokenInfo tokenInfo
    );


}
