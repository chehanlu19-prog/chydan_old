package com.sunyard.woopay.service.message.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.message.entity.UserInfo;
import com.sunyard.woopay.service.message.mapper.UserInfoMapper;
import com.sunyard.woopay.service.message.service.util.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 用户信息实现类
 * @date 2022-03-01 15:57:09
 * @Version 1.0
 */
@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements UserInfoService {

	@Autowired
	private UserInfoMapper userInfoMapper;

	@Override
	public List<UserInfo> selectUserListByTemplateId(String emailTemplateId, String userType) {
		return userInfoMapper.selectUserListByTemplateId(emailTemplateId,userType);
	}
}
