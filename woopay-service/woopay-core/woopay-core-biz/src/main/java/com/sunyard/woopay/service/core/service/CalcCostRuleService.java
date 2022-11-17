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
import com.sunyard.woopay.data.entity.CalcCostRule;
import com.sunyard.woopay.service.core.dto.resp.CalcCostRuleRespDto;

import java.util.List;

/**
 * 计费规则信息表
 *
 * @author pigx code generator
 * @date 2021-12-05 18:10:14
 */
public interface CalcCostRuleService extends IService<CalcCostRule> {

	R<String> saveRule(CalcCostRule calcCostRule);

	Boolean updateRule(CalcCostRule calcCostRule);

	Boolean deleteRule(String ruleId);

	Boolean checkRuleName(CalcCostRule calcCostRule);

	List<CalcCostRuleRespDto> download();
}
