package com.sunyard.woopay.exchange.manager;


import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.sign.dto.TokenInfo;
import com.sunyard.woopay.exchange.token.util.JsonUtils;
import com.sunyard.woopay.exchange.token.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * @Description token实现类
 * @Author : diao.w
 * @Date : 2021/1/28 15:48
 * @Version : 1.0
 */
@Slf4j
@Service
public class DealTokenManager {

    @Autowired
    private RedisUtil redisUtil;

    /**
     * 刷新token超时时间（重新生成并删除原有token信息）
     *
     * @param tokenInfo
     * @return
     */
    public boolean updateActiveTime(TokenInfo tokenInfo) {
        try {
            Date current = new Date();
            Calendar c = Calendar.getInstance();
            c.setTime(current);
            c.add(Calendar.MILLISECOND, tokenInfo.getActiveTime());
            Date expireDate = c.getTime();
            tokenInfo.setExpireTime(DateUtils.format(expireDate, DateUtils.STYLE_TRANS_TIME));
            //先删除redis中原有token值
            redisUtil.del(tokenInfo.getToken());
            //再将新的token值放进Redis中
            redisUtil.setex(tokenInfo.getToken(), tokenInfo.getActiveTime(), JsonUtils.toJsonString(tokenInfo));
        } catch (Exception e) {
            log.error("刷新token失效时间", e);
            return false;
        }
        return true;
    }


    private String dealTime(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat(DateUtils.STYLE_TRANS_TIME);
        return formatter.format(date);
    }


    public boolean delToken(String token) {
        boolean result = true;
        try {
            redisUtil.del(token);
        } catch (Exception e) {
            result = false;
        }
        return result;
    }

    public boolean clearToken() {
        return false;
    }

    /**
     * 将token保存到redis中
     *
     * @param tokenInfo
     * @return
     */
    public boolean saveTokenToRedis(TokenInfo tokenInfo) {
        //将token临时存放到redis中
        try {
            redisUtil.setex(tokenInfo.getToken(), tokenInfo.getActiveTime(), JsonUtils.toJsonString(tokenInfo));
        } catch (Exception e) {
            log.error("保存token出现异常！", e);
            return false;
        }
        return true;

    }


}
