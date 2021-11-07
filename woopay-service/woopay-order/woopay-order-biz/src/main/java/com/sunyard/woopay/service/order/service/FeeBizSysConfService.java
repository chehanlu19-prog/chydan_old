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

package com.sunyard.woopay.service.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.order.po.FeeBizSysConf;

/**
 * 业务系统信息表
 *
 * @author wd
 * @date 2021-04-16 10:40:38
 */
public interface FeeBizSysConfService extends IService<FeeBizSysConf> {

	FeeBizSysConf selectFeeConfByBizSysId(String bizSysId);

	Boolean saveInfo(FeeBizSysConf feeBizSysConf);

	Boolean updateInfo(FeeBizSysConf feeBizSysConf);

	FeeBizSysConf findFeeConf(String bizSysId, String type,String feeType);

	Boolean checkFeeConf(String bizSysId,String feeType,String type);
}
