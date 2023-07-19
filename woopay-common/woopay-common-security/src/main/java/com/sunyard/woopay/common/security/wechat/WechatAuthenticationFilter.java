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

import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.api.common.security.WechatAuthenticationToken;
import com.sunyard.woopay.common.security.exception.ChydanLoginException;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * @author woopay
 * @date 2018/1/9 手机号登录验证filter
 */
@Slf4j
public class WechatAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

	private static final String SPRING_SECURITY_FORM_MOBILE_KEY = "code";

	private static final String LOGIN_PATH_LOGIN = "login";

	private static final String LOGIN_PATH_REGISTER = "register";

	@Getter
	@Setter
	private String wechatParameter = SPRING_SECURITY_FORM_MOBILE_KEY;

	@Getter
	@Setter
	private boolean postOnly = true;

	@Getter
	@Setter
	private AuthenticationEntryPoint authenticationEntryPoint;

	public WechatAuthenticationFilter() {
		super(new AntPathRequestMatcher("/app/wechat/*", "POST"));
	}

	@Override
	@SneakyThrows
	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) {
		if (postOnly && !request.getMethod().equals(HttpMethod.POST.name())) {
			throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
		}



		String path=request.getRequestURI();
		WechatAuthenticationToken mobileAuthenticationToken = null;
		if (path.contains(LOGIN_PATH_LOGIN)) {
			String code = obtainMobile(request);
			code = code.trim();
			if (code == null) {
				code = "";
			}
			log.info("小程序用户登录，code:{}",code);
			mobileAuthenticationToken = new WechatAuthenticationToken(code,LOGIN_PATH_LOGIN,null);
		}else if(path.contains(LOGIN_PATH_REGISTER)) {
			JSONObject requestBody=getRequestBody(request);
			String code=requestBody.get("code").toString();
			log.info("小程序用户注册，code:{}",code);
			String unionid = requestBody.get("unionid").toString();
			mobileAuthenticationToken = new WechatAuthenticationToken(code,LOGIN_PATH_REGISTER,unionid);
		}

		setDetails(request, mobileAuthenticationToken);

		Authentication authResult = null;
		try {
			authResult = this.getAuthenticationManager().authenticate(mobileAuthenticationToken);

			log.debug("Authentication success: " + authResult);
			SecurityContextHolder.getContext().setAuthentication(authResult);

		} catch (Exception failed) {
			SecurityContextHolder.clearContext();
			logger.error("Authentication request failed: " + failed);

			try {
				authenticationEntryPoint.commence(request, response,
						new ChydanLoginException(failed.getMessage(), failed));
			} catch (Exception e) {
				logger.error("authenticationEntryPoint handle error:{}", failed);
			}
		}

		return authResult;
	}

	private String obtainMobile(HttpServletRequest request) {
		return request.getParameter(wechatParameter);
	}

	private void setDetails(HttpServletRequest request, WechatAuthenticationToken authRequest) {
		authRequest.setDetails(authenticationDetailsSource.buildDetails(request));
	}

	private JSONObject getRequestBody(HttpServletRequest request) throws IOException {
		BufferedReader streamReader = new BufferedReader(new InputStreamReader(request.getInputStream(), "UTF-8"));
		StringBuilder responseStrBuilder = new StringBuilder();
		String inputStr;
		while ((inputStr = streamReader.readLine()) != null)
			responseStrBuilder.append(inputStr);
		JSONObject jsonObject = JSONObject.parseObject(responseStrBuilder.toString());
		log.info("requestBody:{}",jsonObject.toJSONString());
		return jsonObject;
	}

}
