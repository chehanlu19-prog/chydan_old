/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */

package com.sunyard.woopay.common.security.wechat;

import com.kuye.chydan.api.common.security.WechatAuthenticationToken;
import com.sunyard.woopay.common.security.component.WoopayPreAuthenticationChecks;
import com.sunyard.woopay.common.security.exception.ChydanLoginException;
import com.sunyard.woopay.common.security.service.WoopayUserDetailsService;
import com.sunyard.woopay.common.security.util.WoopaySecurityMessageSourceUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsChecker;

/**
 * @author woopay
 * @date 2018/8/5 微信登录
 */
@Slf4j
public class WechatAuthenticationProvider implements AuthenticationProvider {

	private MessageSourceAccessor messages = WoopaySecurityMessageSourceUtil.getAccessor();

	private UserDetailsChecker detailsChecker = new WoopayPreAuthenticationChecks();

	@Getter
	@Setter
	private WoopayUserDetailsService userDetailsService;

	@Override
	@SneakyThrows
	public Authentication authenticate(Authentication authentication) {
		WechatAuthenticationToken wechatAuthenticationToken = (WechatAuthenticationToken) authentication;
//		MobileAuthenticationToken wechatAuthenticationToken = (MobileAuthenticationToken) authentication;
		String principal = wechatAuthenticationToken.getPrincipal().toString();
//		if(flag.length<=1){
//			throw new BadCredentialsException(messages
//					.getMessage("AbstractUserDetailsAuthenticationProvider.noopBindAccount", "Noop Bind Account"));
//		}
		UserDetails userDetails=null;
		String errMsg="";
		if(wechatAuthenticationToken.getType().equals("login")){
			//登录
			userDetails = userDetailsService.loadUserBySocialNew(principal);
			errMsg="用户登录异常，请稍后再试！";
		}else if(wechatAuthenticationToken.getType().equals("register")) {
			//注册
			userDetails = userDetailsService.registerUserBySocialNew(principal,wechatAuthenticationToken.getSocialAppId());
			errMsg="用户授权注册异常，请稍后再试！";
		}

		if (userDetails == null) {
			log.debug("Authentication failed: no credentials provided");

			throw new ChydanLoginException(errMsg);
		}

		// 检查账号状态
		detailsChecker.check(userDetails);

		WechatAuthenticationToken authenticationToken = new WechatAuthenticationToken(userDetails,
				userDetails.getAuthorities());
		authenticationToken.setDetails(wechatAuthenticationToken.getDetails());
		return authenticationToken;
	}


	@Override
	public boolean supports(Class<?> authentication) {
		return WechatAuthenticationToken.class.isAssignableFrom(authentication);
	}

}
