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

package com.sunyard.woopay.service.payment.account.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.payment.account.entity.VAccountSystemInfo;

import java.util.List;

/**
 * 外部账户系统表
 *
 * @author pigx code generator
 * @date 2021-03-24 10:24:22
 */
public interface VAccountSystemInfoService extends IService<VAccountSystemInfo> {

    Page<VAccountSystemInfo> pageListAll(Page page,VAccountSystemInfo vAccountSystemInfo);

    List<VAccountSystemInfo> getAccountSystemName(String accountSysId);

    Boolean saveInfo(VAccountSystemInfo vAccountSystemInfo);

    Boolean updateInfo(VAccountSystemInfo vAccountSystemInfo);

    Boolean removeByAccSysId(String accountSysId);

    Boolean getCount(VAccountSystemInfo vAccountSystemInfo);
}
