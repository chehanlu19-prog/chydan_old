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

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.core.dto.req.CustEsealQueryReqDto;
import com.sunyard.woopay.common.core.constant.enums.CertDownloadStatusEnum;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.data.entity.OrderEsealCustInfo;
import com.sunyard.woopay.service.core.service.OrderEsealCustInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 企业电子签章信息表
 *
 * @author pigx code generator
 * @date 2022-03-28 17:34:33
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/core/seal")
@Api(value = "acctesealentinfo", tags = "企业电子签章信息表管理")
public class CusomterSealInfoController {

	@Autowired
	private OrderEsealCustInfoService custInfoService;

	/**
	 * 更新用户签章信息
	 */
	@Inner(value = false)
	@ApiOperation(value = "更新用户签章信息", notes = "更新用户签章信息")
	@PostMapping(value = "/customerSeal/update")
	@ParamVerify
	public R updateCustomerSeal(@RequestBody CustEsealQueryReqDto reqDto) {
		log.info("更新用户签章信息");
		LambdaUpdateWrapper<OrderEsealCustInfo> updateWrapper = Wrappers.lambdaUpdate();
		boolean flag = custInfoService.update(updateWrapper
				.set(OrderEsealCustInfo::getDownloadStatus, CertDownloadStatusEnum.SIDNED.getCode())
				.eq(OrderEsealCustInfo::getCustomerId, reqDto.getCustomerId()));
		if (!flag) {
			return R.failed();
		}
		return R.ok();
	}

}
