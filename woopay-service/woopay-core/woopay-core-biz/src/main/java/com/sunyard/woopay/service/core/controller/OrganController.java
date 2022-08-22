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

import com.kuye.chydan.common.core.constant.R;
import com.sunyard.woopay.common.core.constant.enums.BlngSrcTpEnum;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.CoreAcqGalleryInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.service.core.service.CoreAcqGalleryInfoService;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * 机构信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 14:32:48
 */
@RestController
@AllArgsConstructor
@RequestMapping("/core" )
@Api(value = "机构信息表管理", tags = "内部接口-机构信息表管理")
public class OrganController {

    private final  CoreOrganInfoService coreOrganInfoService;
	private final CoreAcqGalleryInfoService coreAcqGalleryInfoService;


	@Inner(value = false)
    @ApiOperation(value = "获取平台信息", notes = "获取平台信息")
    @PostMapping("/plat/info/get")
    public R getPTDetail(){
        return R.ok(coreOrganInfoService.getPTDetail());
    }

    @Inner(value = false)
    @ApiOperation(value = "获取机构信息", notes = "获取机构信息")
    @PostMapping(value = "/organ/query/list")
    public R<List<CoreOrganInfo>> queryCoreOrganInfos(){
        return R.ok(coreOrganInfoService.selectDic(BlngSrcTpEnum.MERCHANT.getCode()));
    }

	@Inner(value = false)
	@ApiOperation(value = "获取通道信息", notes = "获取通道信息")
	@PostMapping(value = "/query/gallery/infos")
	public R<List<CoreAcqGalleryInfo>> queryGalleryInfos(){
		return R.ok(coreAcqGalleryInfoService.selectGalleryInfos());
	}

}
