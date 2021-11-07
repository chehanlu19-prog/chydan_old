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

package com.sunyard.woopay.service.payment.account.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.service.payment.account.entity.VAccountRouteInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 账户路由信息表
 *
 * @author pigx code generator
 * @date 2021-03-24 10:24:11
 */
@Mapper
public interface VAccountRouteInfoMapper extends WoopayBaseMapper<VAccountRouteInfo> {

    @DS("#last")
    Page<VAccountRouteInfo> pageListAll(Page page, @Param("info")VAccountRouteInfo vAccountRouteInfo,String dsName);

    @DS("#last")
    List<VAccountRouteInfo> getAccountRouteName(@Param("bizSysId") String bizSysId, String dsName);

    @DS("#last")
    VAccountRouteInfo getByAccountRouteId(@Param("accountRouteId")String accountRouteId,String dsName);

    @DS("#last")
    int saveInfo(@Param("info")VAccountRouteInfo vAccountRouteInfo,String dsName);

    @DS("#last")
    int updateInfo(@Param("info")VAccountRouteInfo vAccountRouteInfo,String dsName);


    @DS("#last")
    int deleteByAccRouteId(@Param("accountRouteId")String accountRouteId,String dsName);

    @DS("#last")
    int getCount(@Param("info")VAccountRouteInfo vAccountRouteInfo,String dsName);
}
