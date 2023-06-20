/*
 * Copyright (c) 2020 pig4cloud Authors. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.sunyard.woopay.common.security.service;

import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.sunyard.woopay.admin.api.dto.UserInfo;
import com.sunyard.woopay.admin.api.feign.RemoteUserService;
import com.sunyard.woopay.common.core.constant.CacheConstants;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

/**
 * 用户详细信息
 *
 * @author lengleng hccake
 */
@Slf4j
@RequiredArgsConstructor
public class WoopayMerchantUserDetailsServiceImpl implements WoopayUserDetailsService {

	private final RemoteUserService remoteUserService;

	private final CacheManager cacheManager;

	private final UserDetailsService userDetailsService;

	/**
	 * 手机号登录
	 *
	 * @param username 手机号
	 * @return
	 */
	@Override
	@SneakyThrows
	public UserDetails loadUserByUsername(String username) {
		Cache cache = cacheManager.getCache(CacheConstants.USER_DETAILS);
		if (cache != null && cache.get(username) != null) {
			return cache.get(username, WoopayUser.class);
		}
		R<UserInfo> result = remoteUserService.info(username, SecurityConstants.FROM_IN);
		UserDetails userDetails = getUserDetails(result);
		cache.put(username, userDetails);
		return userDetails;

	}


	/**
	 * 支持所有的 mobile 类型
	 *
	 * @param clientId  目标客户端
	 * @param grantType 授权类型
	 * @return true/false
	 */
	@Override
	public boolean support(String clientId, String grantType) {
		return SecurityConstants.MERCHANT_CLIENT.equals(clientId);
	}


	/**
	 * 排序值 默认取最大的
	 *
	 * @return 排序值
	 */
	@Override
	public int getOrder() {
		return 1;
	}


	@Override
	public UserDetails loadUserBySocial(String code) throws UsernameNotFoundException {
		return getUserDetails(remoteUserService.social(code, SecurityConstants.FROM_IN));
	}
}
