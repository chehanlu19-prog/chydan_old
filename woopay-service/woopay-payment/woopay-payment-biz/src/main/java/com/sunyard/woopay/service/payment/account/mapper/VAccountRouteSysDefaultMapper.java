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
import com.sunyard.woopay.service.payment.account.entity.VAccountRouteSysDefault;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 业务系统默认账户路由表
 *
 * @author pigx code generator
 * @date 2021-04-15 20:53:10
 */
@Mapper
public interface VAccountRouteSysDefaultMapper extends WoopayBaseMapper<VAccountRouteSysDefault> {
    @DS("#last")
    Page<VAccountRouteSysDefault> pageList(Page page, @Param("info")VAccountRouteSysDefault vAccountRouteSysDefault, String dsName);

    @DS("#last")
    int updateInfo(@Param("info")VAccountRouteSysDefault vAccountRouteSysDefault,String dsName);

    @DS("#last")
    int  removeDefault(String bizUsrId,String dsName);

    @DS("#last")
    int saveInfo(@Param("info")VAccountRouteSysDefault vAccountRouteSysDefault,String dsName);

    @DS("#last")
    int getCount(@Param("info")VAccountRouteSysDefault vAccountRouteSysDefault,String dsName);
}
