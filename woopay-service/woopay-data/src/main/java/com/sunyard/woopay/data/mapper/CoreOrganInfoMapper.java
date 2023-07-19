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

package com.sunyard.woopay.data.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.data.dto.resp.FunderAllInfoDto;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.po.OrgAndExpandQueryDto;
import com.sunyard.woopay.data.po.OrgNameResultDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 机构信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 14:32:48
 */
@Mapper
public interface CoreOrganInfoMapper extends WoopayBaseMapper<CoreOrganInfo> {

    Page<CoreOrganInfo> pageList(Page page, @Param("coreOrganInfo") CoreOrganInfo coreOrganInfo);

    OrgNameResultDto queryOrgNameById(String organId);

    List<CoreOrganInfo> queryStatisticalOrderId(String type);

	/**
	 * 根据organId查询资方的基本信息和息费规则扩展信息
	 * @param organId
	 * @return
	 */
	OrgAndExpandQueryDto queryOrganAndExpandInfo(String organId);


	List<FunderAllInfoDto> queryFunderList();
}
