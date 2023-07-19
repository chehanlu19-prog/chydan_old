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

package com.sunyard.woopay.auth.handler;

import cn.hutool.extra.servlet.ServletUtil;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import com.kuye.chydan.service.core.dto.CustLoginLogDto;
import com.sunyard.woopay.admin.api.dto.SysLogDTO;
import com.sunyard.woopay.admin.api.feign.RemoteLogService;
import com.sunyard.woopay.auth.listen.CustomerLoginEventPublisher;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.KeyStrResolver;
import com.sunyard.woopay.common.core.util.WebUtils;
import com.sunyard.woopay.common.log.util.SysLogUtils;
import com.sunyard.woopay.common.security.handler.AuthenticationSuccessHandler;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.HttpClient;
import org.springframework.http.HttpHeaders;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;


/**
 * @author woopay
 * @date 2018/10/8
 */
@Slf4j
@Component
@AllArgsConstructor
public class WoopayAuthenticationSuccessEventHandler implements AuthenticationSuccessHandler {

	private final RemoteLogService logService;

	private final KeyStrResolver tenantKeyStrResolver;

	private final CustomerLoginEventPublisher customerLoginEventPublisher;

	public static final String WXPAYSDK_VERSION = "WXPaySDK/3.0.9";
	public static final String USER_AGENT = WXPAYSDK_VERSION +
			" (" + System.getProperty("os.arch") + " " + System.getProperty("os.name") + " " + System.getProperty("os.version") +
			") Java/" + System.getProperty("java.version") + " HttpClient/" + HttpClient.class.getPackage().getImplementationVersion();

	/**
	 * 处理登录成功方法
	 * <p>
	 * 获取到登录的authentication 对象
	 * @param authentication 登录对象
	 * @param request 请求
	 * @param response 返回
	 */
	@Async
	@Override
	public void handle(Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
		String username = authentication.getName();
		SysLogDTO sysLog = SysLogUtils.getSysLog(request, username);
		sysLog.setTitle(username + "用户登录");
		sysLog.setParams(username);
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		sysLog.setServiceId(WebUtils.extractClientId(header).orElse("N/A"));
		sysLog.setTenantId(Integer.parseInt(tenantKeyStrResolver.key()));
		//TODO 记录四次付用户登录日志
		String path=request.getRequestURI();
		if (path.contains("wechat")) {
			saveLog(username,request);
		}
		logService.saveLog(sysLog, SecurityConstants.FROM_IN);
		log.info("用户：{} 登录成功", username);
	}

	private void saveLog(String customerId, HttpServletRequest request){
		CustLoginLogDto custLoginLogDto=new CustLoginLogDto();
		String requestHeader = request.getHeader("user-agent");
		UserAgent userAgent = UserAgentUtil.parse(requestHeader);
		custLoginLogDto.setCustomerId(customerId);
		custLoginLogDto.setSource("WX_MINI");
		custLoginLogDto.setLoginTime(LocalDateTime.now());
		custLoginLogDto.setLoginIp(ServletUtil.getClientIP(request, new String[0]));
		custLoginLogDto.setOperateSystem(userAgent.getOsVersion());
		custLoginLogDto.setModel(userAgent.getEngine().getName());
		custLoginLogDto.setLoginAgent(requestHeader);
		customerLoginEventPublisher.publish(custLoginLogDto);
	}

}
