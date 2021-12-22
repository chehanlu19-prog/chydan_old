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
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.CoreOrganBizConf;
import com.sunyard.woopay.data.entity.CorePayMethInfo;
import com.sunyard.woopay.service.core.dto.req.InnerPayMethInfoQueryDto;

import java.util.List;

/**
 * 机构业务配置
 *
 * @author pigx code generator
 * @date 2021-11-19 15:26:46
 */
public interface CoreOrganBizConfService extends IService<CoreOrganBizConf> {

	R<String> saveInfo(CoreOrganBizConf coreOrganBizConf);

	Boolean updateInfo(CoreOrganBizConf coreOrganBizConf);

	Boolean deleteById(String  id);

	List<CorePayMethInfo> queryPayMethInfoByCondition(InnerPayMethInfoQueryDto reqDto);

	Page<CoreOrganBizConf> pageList(Page page, CoreOrganBizConf coreOrganBizConf);
}
