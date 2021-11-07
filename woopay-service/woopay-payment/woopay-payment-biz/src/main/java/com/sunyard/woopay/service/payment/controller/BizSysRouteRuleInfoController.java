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

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.entity.BizSysRouteRuleInfo;
import com.sunyard.woopay.service.payment.service.BizSysRouteRuleInfoService;
import com.sunyard.woopay.service.payment.vo.BizSysRouteRuleInfoVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;



/**
 * 业务系统路由规则信息表
 *
 * @author pigx code generator
 * @date 2020-12-18 15:46:58
 */
@RestController
@AllArgsConstructor
@RequestMapping("/bizsysrouteruleinfo" )
@Api(value = "bizsysrouteruleinfo", tags = "业务系统路由规则信息表管理")
public class BizSysRouteRuleInfoController {

    private final BizSysRouteRuleInfoService bizSysRouteRuleInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param bizSysRouteRuleInfoVo 业务系统路由规则信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_bizsysrouteruleinfo_view')" )
    public R getBizSysRouteRuleInfoPage(Page page, BizSysRouteRuleInfoVo bizSysRouteRuleInfoVo) {
    	return R.ok(bizSysRouteRuleInfoService.selectPageVo(page, bizSysRouteRuleInfoVo.getRouteId(), bizSysRouteRuleInfoVo.getBizSysId()));
    }

	/**
	 * 查询网关渠道
	 */
	@ApiOperation(value = "查询网关渠道", notes = "查询网关渠道")
	@GetMapping("/queryGateChdId/{bizSysId}" )
	@PreAuthorize("@pms.hasPermission('base_bizsysrouteruleinfo_view')" )
	public R queryGateChdId(@PathVariable String bizSysId) {
		return R.ok(bizSysRouteRuleInfoService.selectDistinctGateChnId(bizSysId));
	}

	/**
	 * 查询网关银行
	 */
	@ApiOperation(value = "查询网关银行", notes = "查询网关银行")
	@GetMapping("/queryGateBankName" )
	@PreAuthorize("@pms.hasPermission('base_bizsysrouteruleinfo_view')" )
	public R queryGateBankName() {
		return R.ok(bizSysRouteRuleInfoService.selectDistinctGateBankName());
	}




	/**
     * 通过id查询业务系统路由规则信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizsysrouteruleinfo_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(bizSysRouteRuleInfoService.getById(id));
    }

    /**
     * 新增业务系统路由规则信息表
     * @param bizSysRouteRuleInfo 业务系统路由规则信息表
     * @return R
     */
    @ApiOperation(value = "新增业务系统路由规则信息表", notes = "新增业务系统路由规则信息表")
    @SysLog("新增业务系统路由规则信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_bizsysrouteruleinfo_add')" )
    public R save(@RequestBody BizSysRouteRuleInfo bizSysRouteRuleInfo) {
        return R.ok(bizSysRouteRuleInfoService.save(bizSysRouteRuleInfo));
    }

    /**
     * 修改业务系统路由规则信息表
     * @param bizSysRouteRuleInfo 业务系统路由规则信息表
     * @return R
     */
    @ApiOperation(value = "修改业务系统路由规则信息表", notes = "修改业务系统路由规则信息表")
    @SysLog("修改业务系统路由规则信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_bizsysrouteruleinfo_edit')" )
    public R updateById(@RequestBody BizSysRouteRuleInfo bizSysRouteRuleInfo) {
        return R.ok(bizSysRouteRuleInfoService.updateById(bizSysRouteRuleInfo));
    }

    /**
     * 通过id删除业务系统路由规则信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除业务系统路由规则信息表", notes = "通过id删除业务系统路由规则信息表")
    @SysLog("通过id删除业务系统路由规则信息表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizsysrouteruleinfo_del')" )
    public R removeById(@PathVariable String id) {
		UpdateWrapper<BizSysRouteRuleInfo> wrapper = new UpdateWrapper<>();
		wrapper.set("status", "C");
		wrapper.eq("id", id);
        return R.ok(bizSysRouteRuleInfoService.update(wrapper));
    }
}
