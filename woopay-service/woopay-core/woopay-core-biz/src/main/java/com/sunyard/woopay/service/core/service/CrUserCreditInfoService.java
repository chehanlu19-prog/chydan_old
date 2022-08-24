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
import com.kuye.chydan.service.order.dto.resp.UserQuotaResp;
import com.sunyard.woopay.data.entity.CrUserCreditInfo;

/**
 * 用户授信信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:07
 */
public interface CrUserCreditInfoService {

	/**
	 *根据用户号查询授信信息
	 * @param type 用户类型 CUSTOMER-客户 MERCHANT-商户
	 * @param userId
	 * @param quotaType 额度类型 PLAT_QUOTA-平台额度 EXCLUSIVE_QUOTA-专属额度
	 * @return
	 */
	UserQuotaResp queryUserCrInfo(String type, String userId,String quotaType);
	/**
	 *新增用户授信信息
	 * @param crUserCreditInfo
	 * @return
	 */
	//TODO 需要改动
	Boolean saveInfo(CrUserCreditInfo crUserCreditInfo);

	Boolean userCreditIsExist(CrUserCreditInfo crUserCreditInfo);

	Page<CrUserCreditInfo> pageInfo(Page page,CrUserCreditInfo crUserCreditInfo);

}
