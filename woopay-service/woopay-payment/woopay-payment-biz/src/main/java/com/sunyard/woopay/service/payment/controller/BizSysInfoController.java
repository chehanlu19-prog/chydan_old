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

package com.sunyard.woopay.service.payment.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.entity.BizSysInfo;
import com.sunyard.woopay.service.payment.service.BizSysInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 业务系统信息表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:36
 */
@RestController
@AllArgsConstructor
@RequestMapping("/bizsysinfo" )
@Api(value = "bizsysinfo", tags = "业务系统信息表管理")
public class BizSysInfoController {

    private final BizSysInfoService bizSysInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param bizSysInfo 业务系统信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_bizsysinfo_view')" )
    public R getBizSysInfoPage(Page page, BizSysInfo bizSysInfo) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.like(bizSysInfo.getName()!=null,"name",bizSysInfo.getName())
        .eq(bizSysInfo.getBizSysId()!=null,"biz_sys_id",bizSysInfo.getBizSysId())
        .eq(bizSysInfo.getType()!=null,"type",bizSysInfo.getType())
        .ne("status","D");
        return R.ok(bizSysInfoService.page(page, queryWrapper));
    }


    /**
     * 通过id查询业务系统信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizsysinfo_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(bizSysInfoService.getById(id));
    }

	/**
	 * 根据系统编号查询业务系统信息
	 * @param bizSysId
	 * @return
	 */
	@ApiOperation(value = "通过系统编号查询", notes = "通过系统编号查询")
	@GetMapping("/sysInfo/{biz_sys_id}" )
	@PreAuthorize("@pms.hasPermission('base_bizsysinfo_view')" )
	public R getOne(@PathVariable("biz_sys_id" ) String bizSysId) {
		return R.ok(bizSysInfoService.getOne(bizSysId));
	}



	/**
     * 新增业务系统信息表
     * @param bizSysInfo 业务系统信息表
     * @return R
     */
    @ApiOperation(value = "新增业务系统信息表", notes = "新增业务系统信息表")
    @SysLog("新增业务系统信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_bizsysinfo_add')" )
    public R save(@RequestBody BizSysInfo bizSysInfo) {
		return R.ok(bizSysInfoService.saveAndInitSecret(bizSysInfo));
    }

    /**
     * 修改业务系统信息表
     * @param bizSysInfo 业务系统信息表
     * @return R
     */
    @ApiOperation(value = "修改业务系统信息表", notes = "修改业务系统信息表")
    @SysLog("修改业务系统信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_bizsysinfo_edit')" )
    public R updateById(@RequestBody BizSysInfo bizSysInfo) {
        return R.ok(bizSysInfoService.updateById(bizSysInfo));
    }

    /**
     * 通过id删除业务系统信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除业务系统信息表", notes = "通过id删除业务系统信息表")
    @SysLog("通过id删除业务系统信息表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizsysinfo_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(bizSysInfoService.removeById(id));
    }

    /**
     * 查询系统编号---下拉框
     */
//    @ApiOperation(value = "查询系统编号", notes = "查询系统编号")
    @GetMapping("/getSysIdName" )
//    @PreAuthorize("@pms.hasPermission('base_bizsysinfo_view')" )
    public R getSysIdName() {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.ne("status", "D");
        return R.ok(bizSysInfoService.list(queryWrapper));
    }

	@ApiOperation(value = "通过bizSysId更改业务系统状态", notes = "通过bizSysId更改业务系统状态")
	@SysLog("通过bizSysId更改业务系统状态" )
	@PutMapping("/status" )
//	@PreAuthorize("@pms.hasPermission('base_bizsysinfo_status')" )
	public R updateStatus(@RequestBody BizSysInfo bizSysInfo) {
    	return R.ok(bizSysInfoService.updateStatus(bizSysInfo.getBizSysId(), bizSysInfo.getStatus()));
	}
}
