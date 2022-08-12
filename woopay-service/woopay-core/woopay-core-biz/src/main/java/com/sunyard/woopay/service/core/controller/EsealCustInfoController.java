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

package com.sunyard.woopay.service.core.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.service.core.manager.EsealManager;
import com.sunyard.woopay.service.order.dto.req.CustEsealQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.CustEsealQueryRespDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

/**
 * 上上签接口管理
 *
 * @author pigx code order
 * @date 2022-03-28 17:39:43
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/core" )
@Api(value = "eseal", tags = "个人签章管理")
public class EsealCustInfoController {

	@Autowired
	private EsealManager esealManager;

	/**
	 * 生成个人签章
	 */
	@Inner(value = false)
	@ApiOperation(value = "生成个人签章", notes = "生成个人签章")
	@PostMapping( value = "/eseal/query" )
	@ParamVerify
	public R<CustEsealQueryRespDto> custEsealQuery(@RequestBody CustEsealQueryReqDto reqDto) {
		log.info("生成个人签章");
		return esealManager.custEsealQuery(reqDto);
	}

	/**
	 * 下载个人签章
	 */
	@Inner(value = false)
	@ApiOperation(value = "下载个人签章", notes = "下载个人签章")
	@PostMapping( value = "/eseal/download" )
	@ParamVerify
	public void downloadEntEseal(@RequestBody CustEsealQueryReqDto reqDto, HttpServletResponse httpResponse) {
		log.info("下载个人签章");
		esealManager.downloadCustEseal(reqDto.getCustomerId(),httpResponse);
	}
}
