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

package com.sunyard.woopay.service.calc.mapper;

import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.service.calc.dto.BizSysInfoDto;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 业务系统信息表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:36
 */
@Mapper
@Repository
public interface BizSysInfoMapper extends WoopayBaseMapper<BizSysInfo> {

    BizSysInfo getDetailBySysId(@Param("bizSysId") String bizSysId);

    boolean removeById(String id);

    List<BizSysInfo> findBizSys(@Param("bizSysId") String bizSysId, @Param("eventType") String eventType);

    List<BizSysInfoDto> findBizSysAndChannel(@Param("bizSysId") String bizSysId);

}
