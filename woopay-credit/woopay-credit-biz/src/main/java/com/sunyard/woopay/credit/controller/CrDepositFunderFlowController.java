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

package com.sunyard.woopay.credit.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.DepositPageReqDto;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 保证金资方流水表
 *
 * @author pigx code generator
 * @date 2022-04-28 10:32:42
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/crdepositfunderflow")
@Api(value = "crdepositfunderflow", tags = "保证金资方流水表管理")
public class CrDepositFunderFlowController {

	private final CrDepositFunderFlowService crDepositFunderFlowService;


	/**
	 * 保证金流水表分页查询
	 * @param page
	 * @param dto
	 * @return
	 */
	@Inner(value = false)
	@GetMapping("/pageList")
	public Rresult queryPageList(Page page, DepositPageReqDto dto) {
		log.info("保证金流水表分页查询,参数:{}", dto);
		return Rresult.ok(crDepositFunderFlowService.queryPageList(page, dto));
	}

}
