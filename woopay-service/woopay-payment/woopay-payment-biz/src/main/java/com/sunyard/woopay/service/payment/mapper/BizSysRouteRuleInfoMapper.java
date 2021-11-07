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

package com.sunyard.woopay.service.payment.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.service.payment.entity.BizSysGateBankInfo;
import com.sunyard.woopay.service.payment.entity.BizSysMchChannelConf;
import com.sunyard.woopay.service.payment.entity.BizSysRouteRuleInfo;
import com.sunyard.woopay.service.payment.vo.BizSysRouteRuleInfoVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 业务系统路由规则信息表
 *
 * @author pigx code generator
 * @date 2020-12-18 15:46:58
 */
@Mapper
public interface BizSysRouteRuleInfoMapper extends WoopayBaseMapper<BizSysRouteRuleInfo> {

	IPage<BizSysRouteRuleInfoVo> selectPageVo(Page<?> page, @Param("routeId") String routeId,@Param("bizSysId") String bizSysId);

	List<BizSysMchChannelConf> selectDistinctGateChnId(@Param("bizSysId")String bizSysId);

	List<BizSysGateBankInfo> selectDistinctGateBankName();

	Boolean removeById(String id);

}
