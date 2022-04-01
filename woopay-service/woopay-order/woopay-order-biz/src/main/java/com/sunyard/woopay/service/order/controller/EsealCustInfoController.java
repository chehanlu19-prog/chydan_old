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

package com.sunyard.woopay.service.order.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.service.order.bestSign.BestSignManager;
import com.sunyard.woopay.service.order.dto.req.BestSignReqDto;
import com.sunyard.woopay.service.order.dto.req.CustEsealQueryReqDto;
import com.sunyard.woopay.service.order.manager.EsealManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
@RequestMapping("/order/eseal" )
@Api(value = "eseal", tags = "上上签接口管理")
public class EsealCustInfoController {

	@Autowired
	private BestSignManager bestSignManager;

	@Autowired
	private EsealManager esealManager;

	/**
	 * 调上上签接口
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "调上上签接口", notes = "调上上签接口")
	@PostMapping( value = "/bestSign" )
	@ParamVerify
	public R bestSign(@RequestBody BestSignReqDto reqDto) {
		log.info("调上上签接口请求参数:{}", JSON.toJSON(reqDto));
		return bestSignManager.bestSignEnter(reqDto.getRequestUrl(),reqDto.getRequestBody());
	}

	/**
	 * 上上签下载签章图片至文件服务器
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "上上签下载签章图片至文件服务器", notes = "上上签下载签章图片至文件服务器")
	@PostMapping( value = "/signatureImageDownload" )
	@ParamVerify
	public R signatureImageDownload(@RequestParam("account") String account) {
		log.info("上上签下载签章图片至文件服务器");
		return R.ok(bestSignManager.signatureImageDownload(account));
	}


	/**
	 * test
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "", notes = "")
	@PostMapping( value = "/user" )
	@ParamVerify
	public R user(@RequestBody CustEsealQueryReqDto reqDto) {
		log.info("调上上签接口请求参数:{}", JSON.toJSON(reqDto));
		return esealManager.custEsealQuery(reqDto);
	}

	/**
	 * test
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "", notes = "")
	@PostMapping( value = "/download" )
	@ParamVerify
	public R download(@RequestBody CustEsealQueryReqDto reqDto) {
		return R.ok(bestSignManager.signatureImageDownload(reqDto.getCustomerId()));
	}

	/**
	 * test
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "", notes = "")
	@PostMapping( value = "/download1" )
	@ParamVerify
	public void download1() {
//		esealManager.getSignatureImage();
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
