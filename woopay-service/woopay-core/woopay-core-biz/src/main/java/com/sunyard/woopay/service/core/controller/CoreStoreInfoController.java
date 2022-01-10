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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.service.core.service.CoreStoreInfoService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 门店信息表
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:29
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/corestoreinfo" )
@Api(value = "corestoreinfo", tags = "门店信息表管理")
public class CoreStoreInfoController {

    private final  CoreStoreInfoService coreStoreInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param coreStoreInfo 门店信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('core_corestoreinfo_view')" )
    public R getCoreStoreInfoPage(Page page, CoreStoreInfo coreStoreInfo) {
        return R.ok(coreStoreInfoService.page(page, Wrappers.query(coreStoreInfo)));
    }


    /**
     * 通过id查询门店信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('core_corestoreinfo_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(coreStoreInfoService.getById(id));
    }

    /**
     * 新增门店信息表
     * @param coreStoreInfo 门店信息表
     * @return R
     */
    @ApiOperation(value = "新增门店信息表", notes = "新增门店信息表")
    @SysLog("新增门店信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('core_corestoreinfo_add')" )
    public R save(@RequestBody CoreStoreInfo coreStoreInfo) {
        return R.ok(coreStoreInfoService.save(coreStoreInfo));
    }

    /**
     * 修改门店信息表
     * @param coreStoreInfo 门店信息表
     * @return R
     */
    @ApiOperation(value = "修改门店信息表", notes = "修改门店信息表")
    @SysLog("修改门店信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('core_corestoreinfo_edit')" )
    public R updateById(@RequestBody CoreStoreInfo coreStoreInfo) {
        return R.ok(coreStoreInfoService.updateById(coreStoreInfo));
    }

    /**
     * 通过id删除门店信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除门店信息表", notes = "通过id删除门店信息表")
    @SysLog("通过id删除门店信息表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('core_corestoreinfo_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(coreStoreInfoService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param coreStoreInfo 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('core_corestoreinfo_export')" )
    public List<CoreStoreInfo> export(CoreStoreInfo coreStoreInfo) {
        return coreStoreInfoService.list(Wrappers.query(coreStoreInfo));
    }
}
