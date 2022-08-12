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

package com.sunyard.woopay.service.core.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.data.entity.CrUserCreditInfo;

/**
 * 用户授信信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:07
 */
public interface CrUserCreditInfoService extends IService<CrUserCreditInfo> {

	/**
	 *根据用户号查询授信信息
	 * @param type
	 * @param userId
	 * @return
	 */
	CrUserCreditInfo queryUserCrInfo(String type, String userId);
	/**
	 *新增用户授信信息
	 * @param crUserCreditInfo
	 * @return
	 */
	Boolean saveInfo(CrUserCreditInfo crUserCreditInfo);

	Boolean userCreditIsExist(CrUserCreditInfo crUserCreditInfo);

	Page<CrUserCreditInfo> pageInfo(Page page,CrUserCreditInfo crUserCreditInfo);

}
