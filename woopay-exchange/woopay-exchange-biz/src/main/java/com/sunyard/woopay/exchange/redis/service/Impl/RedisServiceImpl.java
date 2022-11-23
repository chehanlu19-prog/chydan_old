package com.sunyard.woopay.exchange.redis.service.Impl;

import com.sunyard.woopay.exchange.redis.service.RedisService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.Serializable;
import java.util.concurrent.TimeUnit;

@Service(value = "redisServiceImpl")
public class RedisServiceImpl implements RedisService, Serializable {

	@Resource
	private RedisTemplate redisTemplate;

	/**
	 * 设置key并设置有效时间
	 * @param key
	 * @param value
	 */
	@Override
	public void set(String key, Object value,long timeOut) {
		//更改在redis里面查看key编码问题
		RedisSerializer redisSerializer =new StringRedisSerializer();
		redisTemplate.setKeySerializer(redisSerializer);
		ValueOperations<String,Object> vo = redisTemplate.opsForValue();
		vo.set(key, value,timeOut, TimeUnit.MINUTES);//设置key并且设置有效时间
	}

	/**
	 * 删除key
	 * @param key
	 * @return
	 */
	@Override
	public Boolean delete(String key) {
		return redisTemplate.delete(key);
	}

	/**
	 * 更新key
	 * @param key
	 * @return
	 */
	@Override
	public Boolean update(String key,long timeOut) {
		return redisTemplate.expire(key, timeOut, TimeUnit.MINUTES);
	}

	/**
	 * 查询key
	 * @param key
	 * @return
	 */
	@Override
	public Object get(String key) {
		ValueOperations<String,Object> vo = redisTemplate.opsForValue();
		return vo.get(key);
	}
}
