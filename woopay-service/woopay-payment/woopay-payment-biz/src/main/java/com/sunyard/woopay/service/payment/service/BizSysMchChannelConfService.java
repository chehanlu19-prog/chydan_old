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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.payment.entity.BizSysMchChannelConf;

/**
 * 支付渠道配置表
 *
 * @author pigx code generator
 * @date 2021-01-11 16:13:55
 */
public interface BizSysMchChannelConfService extends IService<BizSysMchChannelConf> {

    Page<BizSysMchChannelConf> listAll(Page page,BizSysMchChannelConf info);

	BizSysMchChannelConf searchBizMchChannellConf(String bizSysId, String gateChnId);

	Boolean checkName(BizSysMchChannelConf bizSysMchChannelConf);
}
