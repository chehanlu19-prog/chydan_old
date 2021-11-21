//package com.sunyard.woopay.service.channel.cpcn.rabbitmq.config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import java.util.HashMap;
//import java.util.Map;
//
///**
// * @author wd
// * @program: woopay
// * @description: 队列配置延迟策略
// * @date 2021-05-11 14:59:58
// * @Version 1.0
// */
//@Configuration
//public class RabbitDelayConfig {
//	/**
//	 * 补偿策略
//	 * @return
//	 */
//	@Bean
//	public Map<Integer,Integer> compensationRule(){
//		Map map = new HashMap();
//		//第一次 0分钟
//		map.put(1,0);
//		map.put(2,4);
//		map.put(3,10);
//		map.put(4,30);
//		map.put(5,60);
//		return map;
//	}
//
//	/**
//	 * 轮询策略
//	 * @return
//	 */
//	@Bean
//	public Map<Integer,Integer> pollQueryRule(){
//		Map map = new HashMap();
//		//第一次 0分钟
//		map.put(1,0);
//		//第二次 2分钟
//		map.put(2,2);
//		return map;
//	}
//}
