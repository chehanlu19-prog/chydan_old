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
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.entity.BizSysRouteInfo;
import com.sunyard.woopay.service.payment.entity.BizSysRouteRuleInfo;
import com.sunyard.woopay.service.payment.service.BizSysRouteInfoService;
import com.sunyard.woopay.service.payment.service.BizSysRouteRuleInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 业务系统路由信息表
 *
 * @author pigx code generator
 * @date 2020-12-18 15:46:58
 */
@RestController
@AllArgsConstructor
@RequestMapping("/bizsysrouteinfo" )
@Api(value = "bizsysrouteinfo", tags = "业务系统路由信息表管理")
public class BizSysRouteInfoController {

    private final BizSysRouteInfoService bizSysRouteInfoService;

    private final BizSysRouteRuleInfoService bizSysRouteRuleInfoService;
    /**
     * 分页查询
     * @param page 分页对象
     * @param bizSysRouteInfo 业务系统路由信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_bizsysrouteinfo_view')" )
    public R getBizSysRouteInfoPage(Page page, BizSysRouteInfo bizSysRouteInfo) {
        return R.ok(bizSysRouteInfoService.page(page, Wrappers.query(bizSysRouteInfo).eq("status", "N")));
    }


    /**
     * 通过id查询业务系统路由信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizsysrouteinfo_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(bizSysRouteInfoService.getById(id));
    }

	/**
	 * 新增业务系统路由信息表
	 *
	 * @param bizSysRouteInfo 业务系统路由信息表
	 * @return R
	 */
	@ApiOperation(value = "新增业务系统路由信息表", notes = "新增业务系统路由信息表")
	@SysLog("新增业务系统路由信息表")
	@PostMapping
	@PreAuthorize("@pms.hasPermission('base_bizsysrouteinfo_add')")
	public R save(@RequestBody BizSysRouteInfo bizSysRouteInfo) {
		return R.ok(bizSysRouteInfoService.save(bizSysRouteInfo));
	}

	/**
	 * 修改业务系统路由信息表
	 *
	 * @param bizSysRouteInfo 业务系统路由信息表
	 * @return R
	 */
	@ApiOperation(value = "修改业务系统路由信息表", notes = "修改业务系统路由信息表")
	@SysLog("修改业务系统路由信息表")
	@PutMapping
	@PreAuthorize("@pms.hasPermission('base_bizsysrouteinfo_edit')")
	public R updateById(@RequestBody BizSysRouteInfo bizSysRouteInfo) {
		return R.ok(bizSysRouteInfoService.updateById(bizSysRouteInfo));
	}

	/**
	 * 通过id删除业务系统路由信息表
	 *
	 * @param id id
	 * @return R
	 */
	@ApiOperation(value = "通过id删除业务系统路由信息表", notes = "通过id删除业务系统路由信息表")
	@SysLog("通过id删除业务系统路由信息表")
	@DeleteMapping("/{id}")
	@PreAuthorize("@pms.hasPermission('base_bizsysrouteinfo_del')")
	public R removeById(@PathVariable String id) {
		QueryWrapper<BizSysRouteRuleInfo> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("route_id", id);
		queryWrapper.eq("status", "N");
		if (bizSysRouteRuleInfoService.count(queryWrapper) != 0) {
			return R.failed("请先删除其路由规则！");
		}
		return R.ok(bizSysRouteInfoService.removeById(id));
	}

	/**
	 * 查询路由编号---下拉框
	 */
	@GetMapping("/getRouteName")
	public R getBankName() {
		Page page = new Page();
		BizSysRouteInfo info = new BizSysRouteInfo();
		return R.ok(bizSysRouteInfoService.listAll(page, info).getRecords());
	}

	/**
	 * 查询路由编号---下拉框
	 */
	@GetMapping("/getRouteNameBySys")
	public R getBankNameBySys(@Param("bizSysId") String bizSysId) {
		Page page = new Page();
		BizSysRouteInfo info = new BizSysRouteInfo();
		info.setBizSysId(bizSysId);
		return R.ok(bizSysRouteInfoService.listAll(page, info).getRecords());
	}

}
