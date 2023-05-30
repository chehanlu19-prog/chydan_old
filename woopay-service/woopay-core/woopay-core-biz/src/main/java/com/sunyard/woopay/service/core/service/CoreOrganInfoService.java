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

package com.sunyard.woopay.service.core.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.kuye.chydan.service.core.dto.funder.FunderAllDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.po.OrgExpandResultDto;
import com.sunyard.woopay.data.po.OrgNameResultDto;
import com.sunyard.woopay.service.core.dto.resp.CoreOrganInfoRespDto;

import java.util.List;

/**
 * 机构信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 14:32:48
 */
public interface CoreOrganInfoService extends IService<CoreOrganInfo> {

    CoreOrganInfo getPTDetail();

    Boolean AddOrUpd(CoreOrganInfo coreOrganInfo);

	R<Page<CoreOrganInfoRespDto>> pageList(Page page, CoreOrganInfo coreOrganInfo);

    Boolean saveInfo(CoreOrganInfo coreOrganInfo);

    Boolean checkName(CoreOrganInfo coreOrganInfo);

    Boolean deleteById(String  id);

	List<CoreOrganInfo> selectDic(String type);

	List<CoreOrganInfo> selectDicAll();

	OrgNameResultDto queryOrgNameById(String organId);

	CoreOrganInfo queryOrgInfo(CoreOrganInfo coreOrganInfo);

    List<CoreOrganInfo> queryOrgInfoListByCondition(CoreOrganInfo coreOrganInfo);

	/**
	 * 查询所有资方信息
	 * @return
	 */
	List<CoreOrganInfo> queryAllFunderInfo();

	OrgExpandResultDto queryOrganAndExpandInfo(String organId);

	CoreOrganInfo getOrganInfo(String organId);

	/**
	 * 查询资方列表
	 * @return
	 */
	List<FunderAllDto> queryFunderList();
}
