//package com.sunyard.woopay.service.order.config;
//
//import feign.Retryer;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import java.util.concurrent.TimeUnit;
//
///**
// * @Description Feign配置
// * @Author : diao.w
// * @Date : 2021/1/25 14:26
// * @Version : 1.0
// */
//@Configuration
//public class FeignConfig {
//
//	@Bean
//	public Retryer feignRetryer() {
//		return new Retryer.Default(100, TimeUnit.SECONDS.toMillis(1), 5);
//	}
//}
