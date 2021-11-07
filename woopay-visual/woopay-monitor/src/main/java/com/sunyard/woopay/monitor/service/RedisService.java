package com.sunyard.woopay.monitor.service;

import java.util.Map;

/**
 * @author woopay
 * @date 2019-05-08
 * <p>
 * redis 监控
 */
public interface RedisService {

	/**
	 * 获取内存信息
	 * @return
	 */
	Map<String, Object> getInfo();

}
