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

package com.sunyard.woopay.service.message.service.util;


import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.message.entity.SignRule;
import com.sunyard.woopay.service.message.entity.UserInfo;

import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 用户信息业务实现
 * @date 2022-01-16 10:01:13
 * @Version 1.0
 */
public interface UserInfoService extends IService<UserInfo> {


	List<UserInfo> selectUserListByTemplateId(String emailTemplateId,String userType);
}
