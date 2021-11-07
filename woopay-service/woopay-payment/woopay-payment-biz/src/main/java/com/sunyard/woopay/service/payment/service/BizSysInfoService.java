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

package com.sunyard.woopay.service.payment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.payment.entity.BizSysInfo;

/**
 * 业务系统信息表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:36
 */
public interface BizSysInfoService extends IService<BizSysInfo> {

	<E extends IPage<BizSysInfo>> E page(E page, BizSysInfo bizSysInfo);

	BizSysInfo getDetailBySysId(String sysId);


	BizSysInfo getOne(String bizSysId);

	boolean removeById(String id);

	boolean updateStatus(String bizSysId, String status);

	/**
	 * 新建业务系统并初始化秘钥信息
	 * @param entity
	 * @return
	 */
	boolean saveAndInitSecret(BizSysInfo entity);
}
