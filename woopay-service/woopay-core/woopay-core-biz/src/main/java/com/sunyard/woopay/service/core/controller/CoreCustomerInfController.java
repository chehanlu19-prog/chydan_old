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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.service.core.service.CoreCustomerInfService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 客户基本信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:31:00
 */
@RestController
@AllArgsConstructor
@RequestMapping("/corecustomerinf" )
@Api(value = "客户基本信息管理", tags = "内部接口-客户基本信息管理")
public class CoreCustomerInfController {

    private final  CoreCustomerInfService coreCustomerInfService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param coreCustomerInf 客户基本信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('core_corecustomerinf_view')" )
    public R getCoreCustomerInfPage(Page page, CoreCustomerInf coreCustomerInf) {
        return R.ok(coreCustomerInfService.pageInfo(page, coreCustomerInf));
    }


    /**
     * 通过id查询客户基本信息表
     * @param customerId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{customerId}" )
    @PreAuthorize("@pms.hasPermission('core_corecustomerinf_view')" )
    public R getById(@PathVariable("customerId" ) String customerId) {
        return R.ok(coreCustomerInfService.getById(customerId));
    }

    /**
     * 新增客户基本信息表
     * @param coreCustomerInf 客户基本信息表
     * @return R
     */
    @ApiOperation(value = "新增客户基本信息表", notes = "新增客户基本信息表")
    @SysLog("新增客户基本信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('core_corecustomerinf_add')" )
    public R save(@RequestBody CoreCustomerInf coreCustomerInf) {
        return R.ok(coreCustomerInfService.save(coreCustomerInf));
    }

    /**
     * 修改客户基本信息表
     * @param coreCustomerInf 客户基本信息表
     * @return R
     */
    @ApiOperation(value = "修改客户基本信息表", notes = "修改客户基本信息表")
    @SysLog("修改客户基本信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('core_corecustomerinf_edit')" )
    public R updateById(@RequestBody CoreCustomerInf coreCustomerInf) {
        return R.ok(coreCustomerInfService.updateById(coreCustomerInf));
    }

    /**
     * 通过id删除客户基本信息表
     * @param customerId id
     * @return R
     */
    @ApiOperation(value = "通过id删除客户基本信息表", notes = "通过id删除客户基本信息表")
    @SysLog("通过id删除客户基本信息表" )
    @DeleteMapping("/{customerId}" )
    @PreAuthorize("@pms.hasPermission('core_corecustomerinf_del')" )
    public R removeById(@PathVariable String customerId) {
        return R.ok(coreCustomerInfService.removeById(customerId));
    }

	/**
	 * 获取客户信息下拉列表数据
	 * @return R
	 */
	@SysLog("获取客户信息下拉列表数据")
	@GetMapping("/all/selectDic")
	public R selectDicAll() {
		return R.ok(coreCustomerInfService.selectDicAll());
	}

}
