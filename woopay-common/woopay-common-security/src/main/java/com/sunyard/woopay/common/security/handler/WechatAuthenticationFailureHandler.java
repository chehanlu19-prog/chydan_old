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

package com.sunyard.woopay.common.security.handler;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.http.HttpUtil;
import com.kuye.chydan.common.core.constant.Rresult;
import com.sunyard.woopay.common.core.util.WebUtils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.AuthenticationEntryPointFailureHandler;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author woopay
 * @date 2023-05-22
 * <p>
 * 微信登录失败处理
 */
@Slf4j
public class WechatAuthenticationFailureHandler implements
		AuthenticationEntryPoint {


//	/**
//	 * Called when an authentication attempt fails.
//	 * @param request the request during which the authentication attempt occurred.
//	 * @param response the response.
//	 * @param exception the exception which was thrown to reject the authentication
//	 */
//	@Override
//	@SneakyThrows
//	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
//			AuthenticationException exception) {
//		log.debug("微信登录失败:{}", exception.getLocalizedMessage());
//		WebUtils.renderJson(response,Rresult.failed("FAILED","微信登录失败"));
//	}

	@Override
	@SneakyThrows
	public void commence(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, AuthenticationException e){
		log.debug("微信登录失败:{}", e.getLocalizedMessage());
		WebUtils.renderJson(httpServletResponse,Rresult.failed("FAILED","微信登录失败"));
	}
}