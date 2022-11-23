package com.sunyard.woopay.exchange.redis.service;

public interface RedisService {

	void set(String key, Object value,long timeOut);

	Boolean delete(String key);

	Boolean update(String key,long timeOut);

	Object get(String key);

}
