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

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.CoreOrganExpandInfo;

import java.util.List;
import java.util.Map;

/**
 * 机构扩展信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:26:43
 */
public interface CoreOrganExpandInfoService extends IService<CoreOrganExpandInfo> {

    Boolean saveInfo(CoreOrganExpandInfo coreOrganExpandInfo);

	Boolean updataInfo(CoreOrganExpandInfo coreOrganExpandInfo);

	List<Map<String,Object>> getOpenWindowData(String organId);

	R uploadImage(CoreOrganExpandInfo coreOrganExpandInfo);

	R bindBankCard(CoreOrganExpandInfo coreOrganExpandInfo);

	R signApply(CoreOrganExpandInfo coreOrganExpandInfo);

}
