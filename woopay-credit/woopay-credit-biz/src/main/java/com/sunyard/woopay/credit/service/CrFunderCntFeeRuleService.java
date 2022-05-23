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

package com.sunyard.woopay.credit.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.credit.dto.req.CrFunderCntFeeRuleDto;
import com.sunyard.woopay.credit.entity.CrFunderCntFeeRule;

/**
 * 资方计费规则
 *
 * @author pigx code generator
 * @date 2022-05-19 14:43:45
 */
public interface CrFunderCntFeeRuleService extends IService<CrFunderCntFeeRule> {

	Page<CrFunderCntFeeRule> pageList(Page page,CrFunderCntFeeRuleDto crFunderCntFeeRule);


	Rresult loginDel(long id);

	Rresult updateRule(CrFunderCntFeeRule rule);
}
