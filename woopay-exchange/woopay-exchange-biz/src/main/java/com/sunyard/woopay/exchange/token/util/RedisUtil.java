package com.sunyard.woopay.exchange.token.util;


import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

/**
 * @Description Redis 工具类
 * @Author : diao.w
 * @Date : 2021/1/28 9:57
 * @Version : 1.0
 */
@Component
public class RedisUtil {

	public  JedisPool jedisPool =  new JedisPool( "172.16.0.170", 6379);;


	public void setJedisPool(JedisPool jedisPool ) {
		this.jedisPool = jedisPool;
	}




	//添加
	public  void set( String key , String value ) {
		Jedis jedis = this.jedisPool.getResource( );
		jedis.set( key , value );
		this.jedisPool.returnResource( jedis );
	}

	//添加，带超时时间
	public void setex( String key , int seconds , String value ) {
		Jedis jedis = this.jedisPool.getResource( );
		jedis.setex( key , seconds , value );
		this.jedisPool.returnResource( jedis );
	}

	//获取
	public String get( String key ) {
		Jedis jedis = this.jedisPool.getResource( );
		String value = jedis.get( key );
		this.jedisPool.returnResource( jedis );
		return value;
	}

	//查看某个键是否存在
	public boolean exists( String key ) {
		Jedis jedis = this.jedisPool.getResource( );
		Boolean exists = jedis.exists( key );
		this.jedisPool.returnResource( jedis );
		return exists;
	}

	//查看超时时间
	public Long ttl( String key ) {
		Jedis jedis = this.jedisPool.getResource( );
		Long ttl = jedis.ttl( key );
		this.jedisPool.returnResource( jedis );
		return ttl;
	}

	//删除
	public void del( String key ) {
		Jedis jedis = this.jedisPool.getResource( );
		jedis.del( key );
		this.jedisPool.returnResource( jedis );
	}

}
