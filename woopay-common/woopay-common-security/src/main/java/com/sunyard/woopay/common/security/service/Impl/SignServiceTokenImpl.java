package com.sunyard.woopay.common.security.service.Impl;

import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.dto.SignKeys;
import com.sunyard.woopay.common.security.service.SignService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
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

    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public boolean validateSign(Map<String, String> parameters, String token, SignKeys keys) {
        ValueOperations<String, Object> vo = redisTemplate.opsForValue();
        if (StringUtils.isEmpty(token)) {
            throw new ParamValidateMissException("MISS_TOKEN", "必须在请求头中上送token");
        }
        Object o = vo.get(token);
        if (o == null) {
            throw new AuthValidateException("INVALID_AUTH", "无效的token");
        }
        // TODO 后期增加订单与token的校验
        return true;
    }

    @Override
    public String sign(Map<String, String> parameters, SignKeys keys) {
        return null;
    }
}
