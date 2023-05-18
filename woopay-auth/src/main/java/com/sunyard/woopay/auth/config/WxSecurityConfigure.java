/*
 *
 *      Copyright (c) 2018-2025, woopay All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the pig4cloud.com developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: woopay
 *
 */

package com.sunyard.woopay.auth.config;

import com.sunyard.woopay.common.security.handler.WechatLoginSuccessHandler;
import com.sunyard.woopay.common.security.wechat.WechatSecurityConfigurer;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

/**
 * @author woopay
 * @date 2023/04/19 微信登录认证相关配置
 */
@Primary
@Order(90)
@Configuration
public class WxSecurityConfigure extends WebSecurityConfigurerAdapter {

	@Override
	@SneakyThrows
	protected void configure(HttpSecurity http) {
		http.formLogin()
//				.loginPage("/token/login").loginProcessingUrl("/token/form")
//				.successHandler(tenantSavedRequestAwareAuthenticationSuccessHandler())
//				.failureHandler(authenticationFailureHandler()).and().logout()
//				.logoutSuccessHandler(logoutSuccessHandler()).deleteCookies("JSESSIONID").invalidateHttpSession(true)
				.and().authorizeRequests().antMatchers("/app/wechat/login").permitAll()
				.anyRequest().authenticated().and().csrf().disable().apply(wechatSecurityConfigurer());
	}


	@Bean
	public WechatSecurityConfigurer wechatSecurityConfigurer() {
		return new WechatSecurityConfigurer();
	}

	/**
	 * https://spring.io/blog/2017/11/01/spring-security-5-0-0-rc1-released#password-storage-updated
	 * Encoded password does not look like BCrypt
	 * @return PasswordEncoder
	 */

	@Bean
	public AuthenticationSuccessHandler wechatLoginSuccessHandler () {
		return new WechatLoginSuccessHandler();
	}
}
