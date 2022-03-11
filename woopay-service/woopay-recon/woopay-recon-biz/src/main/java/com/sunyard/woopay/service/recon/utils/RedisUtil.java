package com.sunyard.woopay.service.recon.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/11 0011 17:00
 * @Description: redis工具类
 */
@Component
public class RedisUtil {

	@Autowired
	private StringRedisTemplate redisTemplate;

	/**
	 * 新增集合数据
	 * @param setKey
	 * @param member
	 * @return
	 */
	public Long add(String setKey, String member) {
		return redisTemplate.opsForSet().add(setKey, member);
	}

	/**
	 * 求两个set集合的交集
	 * @param setKey
	 * @param otherSetKey
	 * @return
	 */
	public Set<String> sinter(String setKey, String otherSetKey) {
		return redisTemplate.opsForSet().intersect(setKey, otherSetKey);
	}

	/**
	 * 求两个set集合的交集,并将交集保存到指定的set集合
	 * @param setKey
	 * @param otherSetKey
	 * @param destSetKey
	 * @return
	 */
	public Long sinterstore(int ttl, String setKey, String otherSetKey, String destSetKey) {
		Long count = redisTemplate.opsForSet()
				.intersectAndStore(setKey, otherSetKey, destSetKey);
//		redisTemplate.expire(destSetKey, ttl, TimeUnit.SECONDS);
		return count;
	}

	/**
	 * 求两个set集合的差集
	 * @param setKey
	 * @param otherSetKey
	 * @return
	 */
	public Set<String> sdiff(String setKey, String otherSetKey) {
		return redisTemplate.opsForSet().difference(setKey, otherSetKey);
	}

	/**
	 * 求两个set集合的差集,并将差集保存到指定的set集合
	 * @param setKey
	 * @param otherSetKey
	 * @param destSetKey
	 * @return
	 */
	public Long sdiffstore(int ttl, String setKey, String otherSetKey, String destSetKey) {
		Long count = redisTemplate.opsForSet()
				.differenceAndStore(setKey, otherSetKey, destSetKey);
//		redisTemplate.expire(destSetKey, ttl, TimeUnit.SECONDS);
		return count;
	}

	/**
	 * 求两个set集合的合集,并将差集保存到指定的set集合
	 * @param ttl
	 * @param setKey
	 * @param otherSetKey
	 * @param destSetKey
	 * @return
	 */
	public Long unionAndStore(int ttl, String setKey, String otherSetKey, String destSetKey) {
		Long count = redisTemplate.opsForSet()
				.unionAndStore(setKey, otherSetKey, destSetKey);
		redisTemplate.expire(destSetKey, ttl, TimeUnit.SECONDS);
		return count;
	}

	/**
	 * set的size
	 * @param setKey
	 * @return
	 */
	public Long ssize(String setKey) {
		return redisTemplate.opsForSet().size(setKey);
	}

	/**
	 * 返回set的所有集合
	 * @param setKey
	 * @return
	 */
	public Set<String> smembers(String setKey) {
		return redisTemplate.opsForSet().members(setKey);
	}

	/**
	 * 根据key删除缓存
	 * @param setKey
	 * @return
	 */
	public Boolean deleteSet(String setKey) {
		return redisTemplate.delete(setKey);
	}
}
