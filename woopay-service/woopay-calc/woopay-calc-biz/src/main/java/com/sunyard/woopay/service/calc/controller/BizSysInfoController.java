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

package com.sunyard.woopay.service.calc.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.calc.service.BizSysInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 业务系统信息表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:36
 */
@RestController
@AllArgsConstructor
@RequestMapping("/bizsysinfo")
@Api(value = "bizsysinfo", tags = "业务系统管理接口")
public class BizSysInfoController {

    private final BizSysInfoService bizSysInfoService;

    /**
     * 根据系统编号查询业务系统信息
     *
     * @param bizSysId
     * @return
     */
	@Inner(false)
    @ApiOperation(value = "查询业务系统信息", notes = "根据系统编号查询业务系统")
    @GetMapping("/findOne/{biz_sys_id}")
    public R findOne(@PathVariable("biz_sys_id") String bizSysId) {
        return R.ok(bizSysInfoService.findOne(bizSysId));
    }

    /**
     * 根据系统编号查询业务系统信息
     *
     * @param bizSysId
     * @return
     */
    @ApiOperation(value = "查询业务系统秘钥信息", notes = "根据系统编号查询业务系统秘钥")
    @GetMapping("/findSecretKey/{bizSysId}/{signType}")
    public R findSecretKey(@PathVariable String bizSysId, @PathVariable String signType) {
        return R.ok(bizSysInfoService.findSecretKey(bizSysId, signType));
    }

    /**
     * 根据对账事件类型，查询业务系统（默认查询所有）
     * @param bizSysId
     * @return
     */
    @Inner(false)
    @ApiOperation(value = "查询业务系统信息", notes = "根据对账事件类型，查询业务系统")
    @PostMapping("/findBizSysByEvent")
    public R findBizSysByEvent(@RequestParam(value = "bizSysId" , required = false) String bizSysId, @RequestParam("eventType") String eventType) {
        return R.ok(bizSysInfoService.findBizSysByEvent(bizSysId, eventType));
    }

	/**
	 * 查询单个业务系统信息
	 * @param bizSysId
	 * @return
	 */
	@Inner(false)
	@ApiOperation(value = "查询业务系统信息", notes = "根据系统编号查询业务系统")
	@PostMapping("/searchBizSysInfo")
	public R searchBizSysInfo(@RequestParam("bizSysId") String bizSysId) {
		return R.ok(bizSysInfoService.findOne(bizSysId));
	}

    /**
     * 查询业务系统及开通支付通道配置
     * @param bizSysId
     * @return
     */
    @Inner(false)
    @ApiOperation(value = "查询业务系统及开通支付通道配置", notes = "查询业务系统及开通支付通道配置")
    @RequestMapping("/findBizSysAndChannel")
    public R findBizSysAndChannel(@RequestParam(value="bizSysId", required=false) String bizSysId){
	    return R.ok(bizSysInfoService.findBizSysAndChannel(bizSysId));
    }

}
