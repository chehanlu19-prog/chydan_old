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
import com.sunyard.woopay.service.payment.account.entity.VAccountRouteInfo;

import java.util.List;

/**
 * 账户路由信息表
 *
 * @author pigx code generator
 * @date 2021-03-24 10:24:11
 */
public interface VAccountRouteInfoService extends IService<VAccountRouteInfo> {

    Page<VAccountRouteInfo> pageListAll(Page page,VAccountRouteInfo vAccountRouteInfo);

    List<VAccountRouteInfo> getAccountRouteName(String biz_sys_id);

    VAccountRouteInfo getByAccountRouteId(String accountRouteId);

    Boolean saveInfo(VAccountRouteInfo vAccountRouteInfo);

    Boolean updateInfo(VAccountRouteInfo vAccountRouteInfo);

    Boolean deleteByAccRouteId(String accRouteId);

    Boolean getCount(VAccountRouteInfo vAccountRouteInfo);
}
