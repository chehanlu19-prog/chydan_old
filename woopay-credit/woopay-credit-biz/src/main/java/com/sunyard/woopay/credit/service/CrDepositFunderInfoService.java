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

package com.sunyard.woopay.credit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;

import java.util.List;

/**
 * 保证金资方统计信息表
 *
 * @author pigx code generator
 * @date 2022-04-28 10:32:42
 */

public interface CrDepositFunderInfoService extends IService<CrDepositFunderInfo> {

	int updateByFunderId(CrDepositFunderInfo crDepositFunderInfo);

	/**
	 * 这个也是查拆蛋计算的保证金流水
	 * @return
	 */
	List<CrDepositFunderInfo> queryAll(String operator);

	/**
	 * 这个是平台操作的那条记录
	 * @param funderId
	 * @return
	 */
	CrDepositFunderInfo queryOne(String funderId,String funderName);

}
