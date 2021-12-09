package com.sunyard.woopay.service.core.manager;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.TimeUtils;
import com.sunyard.woopay.common.security.token.dto.WoopayTokenCache;
import com.sunyard.woopay.common.security.token.dto.WoopayTokenInfo;
import com.sunyard.woopay.common.security.token.service.TokenService;
import com.sunyard.woopay.service.core.dto.TokenApplyReqContent;
import com.sunyard.woopay.service.core.dto.TokenApplyRespContent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/5 11:16
 */
@Slf4j
@Service
public class TokenManager {

    @Resource
    private RedisTemplate redisTemplate;

    @Autowired
    private TokenService tokenService;

    public TokenApplyRespContent createToken(ApiReqDto<TokenApplyReqContent> apiReqDto) {
        // 组装token数据
        WoopayTokenInfo woopayTokenInfo = createTokenInfo(apiReqDto);
        // 生成token
        String token = tokenService.sign(woopayTokenInfo);
        if (StringUtils.isEmpty(token)) {
            log.error("token生成异常！");
            throw new BusinessProcessFailException("2001", "token生成失败");
        }
        // 存放token
        WoopayTokenCache cache = packWoopayTokenCache(apiReqDto, woopayTokenInfo, token);
        // 存放在redis
        set(token, cache, cache.getActiveTime());
        return new TokenApplyRespContent(token);
    }

    private WoopayTokenCache packWoopayTokenCache(ApiReqDto<TokenApplyReqContent> apiReqDto, WoopayTokenInfo woopayTokenInfo, String token) {
        WoopayTokenCache cache = BeanUtils.copyProperties(woopayTokenInfo, WoopayTokenCache.class);
        int overTimeMill = TimeUtils.minutesToMilliseconds(Integer.valueOf(apiReqDto.getContent().getOverTime()));
        cache.setActiveTime(overTimeMill);
        // 创建时间转换为日期
        Date createdDate = DateUtils.toDate(cache.getCreateTime(), DateUtils.STYLE_YYYYMMDDHHMMSS_24);
        // 计算失效时间
        Date expireTime = DateUtils.addDateTime(createdDate, overTimeMill, Calendar.MILLISECOND);
        cache.setExpireTime(DateUtils.format(expireTime, DateUtils.STYLE_YYYYMMDDHHMMSS_24));
        cache.setToken(token);
        return cache;
    }

    private WoopayTokenInfo createTokenInfo(ApiReqDto apiReqDto) {
        return new WoopayTokenInfo(apiReqDto.getSourceType(), apiReqDto.getSourceId(), DateUtils.format(new Date(), DateUtils.STYLE_YYYYMMDDHHMMSS_24));
    }

    private void set(String key, Object value, long timeOut) {
        //更改在redis里面查看key编码问题
        RedisSerializer redisSerializer = new StringRedisSerializer();
        redisTemplate.setKeySerializer(redisSerializer);
        ValueOperations<String, Object> vo = redisTemplate.opsForValue();
        vo.set(key, value, timeOut, TimeUnit.MINUTES);//设置key并且设置有效时间
    }
}
