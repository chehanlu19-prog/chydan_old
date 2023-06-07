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

package com.sunyard.woopay.common.security.service;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.common.core.dto.v2.ChydanPayCustomer;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.kuye.chydan.service.core.api.feign.ChydanNewCoreFeign;
import com.kuye.chydan.service.core.dto.wechat.ChydanUserResp;
import com.kuye.chydan.service.core.dto.wechat.WechatLoginDto;
import com.kuye.chydan.service.core.dto.wechat.WechatRegisterDto;
import com.sunyard.woopay.admin.api.dto.UserInfo;
import com.sunyard.woopay.admin.api.entity.SysUser;
import com.sunyard.woopay.admin.api.feign.RemoteUserService;
import com.sunyard.woopay.common.core.constant.CacheConstants;
import com.sunyard.woopay.common.core.constant.CommonConstants;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.exception.ChydanLoginException;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * 用户详细信息
 *
 * @author woopay
 */
@Slf4j
@Primary
@RequiredArgsConstructor
public class WoopayUserDetailsServiceImpl implements WoopayUserDetailsService {

	private final RemoteUserService remoteUserService;

	private final CacheManager cacheManager;


	private final ChydanNewCoreFeign chydanNewCoreFeign;

	/**
	 * 用户密码登录
	 * @param username 用户名
	 * @return
	 * @throws UsernameNotFoundException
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
	 * 根据社交登录code 登录
	 * @param inStr TYPE@CODE
	 * @return UserDetails
	 * @throws UsernameNotFoundException
	 */
	@Override
	@SneakyThrows
	public UserDetails loadUserBySocial(String inStr) {
		return getUserDetails(remoteUserService.social(inStr, SecurityConstants.FROM_IN));
	}

	@Override
	public UserDetails loadUserBySocialNew(String code) throws UsernameNotFoundException {
		Cache cache = cacheManager.getCache(CacheConstants.CHYDAN_PAY_CUST_DETAILS);
		Set<String> dbAuthsSet = new HashSet<>();
		dbAuthsSet.add("MINI");
		Collection<? extends GrantedAuthority> authorities = AuthorityUtils
				.createAuthorityList(dbAuthsSet.toArray(new String[0]));
		//TODO 调用新核心微信用户登录
		WechatLoginDto wechatLoginDto=new WechatLoginDto();
		wechatLoginDto.setCode(code);
		Rresult<ChydanUserResp> rresult=chydanNewCoreFeign.wxLogin(wechatLoginDto,SecurityConstants.FROM_IN);
		log.info("调用新核心微信用户登录响应结果:{}",rresult);
		if(rresult.isFail()){
			throw new ChydanLoginException(rresult.getMsg());
		}
		ChydanUserResp chydanUserResp=rresult.getData();
		UserDetails userDetails=new ChydanPayCustomer(chydanUserResp.getCustomerId(), chydanUserResp.getCustomerName(), chydanUserResp.getMobile(), chydanUserResp.getSocialOpenId(),
					chydanUserResp.getSocialAppId(), chydanUserResp.getStatus(), true, true, true,
					!CommonConstants.STATUS_LOCK.equals("1"), authorities,chydanUserResp.getPassword(),chydanUserResp.getNickname(),
				chydanUserResp.getAvatar(),chydanUserResp.getSocialType());
		cache.put(chydanUserResp.getCustomerId(),userDetails);
		return  userDetails;
	}

	@Override
	public UserDetails registerUserBySocialNew(String code, String socialAppId) throws UsernameNotFoundException {
		Cache cache = cacheManager.getCache(CacheConstants.CHYDAN_PAY_CUST_DETAILS);

		Set<String> dbAuthsSet = new HashSet<>();
		dbAuthsSet.add("MINI");
		Collection<? extends GrantedAuthority> authorities = AuthorityUtils
				.createAuthorityList(dbAuthsSet.toArray(new String[0]));
		//TODO 调用新核心微信用户注册
		WechatRegisterDto wechatRegisterDto=new WechatRegisterDto();
		wechatRegisterDto.setCode(code);
		wechatRegisterDto.setSocialAppId(socialAppId);
		Rresult<ChydanUserResp> rresult=chydanNewCoreFeign.wxRegister(wechatRegisterDto);
		log.info("调用新核心微信用户注册响应结果:{}",rresult);
		if(rresult.isFail()){
			throw new ChydanLoginException("注册授权失败，请稍候再试！");
		}
		ChydanUserResp chydanUserResp=rresult.getData();
		UserDetails userDetails=new ChydanPayCustomer(chydanUserResp.getCustomerId(), chydanUserResp.getCustomerName(), chydanUserResp.getMobile(), chydanUserResp.getSocialOpenId(),
				chydanUserResp.getSocialAppId(), chydanUserResp.getStatus(), true, true, true,
				!CommonConstants.STATUS_LOCK.equals("1"), authorities,chydanUserResp.getPassword(),chydanUserResp.getNickname(),
				chydanUserResp.getAvatar(),chydanUserResp.getSocialType());
		cache.put(chydanUserResp.getCustomerId(),userDetails);
		return  userDetails;
	}

	/**
	 * 构建userdetails
	 * @param result 用户信息
	 * @return
	 */
	private UserDetails getUserDetails(R<UserInfo> result) {
		if (result == null || result.getData() == null) {
			throw new UsernameNotFoundException("用户不存在");
		}

		UserInfo info = result.getData();
		Set<String> dbAuthsSet = new HashSet<>();
		if (ArrayUtil.isNotEmpty(info.getRoles())) {
			// 获取角色
			Arrays.stream(info.getRoles()).forEach(roleId -> dbAuthsSet.add(SecurityConstants.ROLE + roleId));
			// 获取资源
			dbAuthsSet.addAll(Arrays.asList(info.getPermissions()));

		}
		Collection<? extends GrantedAuthority> authorities = AuthorityUtils
				.createAuthorityList(dbAuthsSet.toArray(new String[0]));
		SysUser user = info.getSysUser();
		boolean enabled = StrUtil.equals(user.getLockFlag(), CommonConstants.STATUS_NORMAL);
		// 构造security用户

		return new WoopayUser(user.getUserId(), user.getDeptId(), user.getPhone(), user.getAvatar(), user.getTenantId(),
				user.getUsername(), SecurityConstants.BCRYPT + user.getPassword(), enabled, true, true,
				!CommonConstants.STATUS_LOCK.equals(user.getLockFlag()), authorities, user.getOrganId(), user.getOrganName(), user.getOrganType(), user.getStoreId());
	}

}
