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
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.data.entity.CoreCodeBindInfo;
import com.sunyard.woopay.service.core.service.CoreCodeBindInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 静态码绑定关系表
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:25
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/corecodebindinfo" )
@Api(value = "corecodebindinfo", tags = "静态码绑定关系表管理")
public class CoreCodeBindInfoController {

    private final  CoreCodeBindInfoService coreCodeBindInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param coreCodeBindInfo 静态码绑定关系表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('core_corecodebindinfo_view')" )
    public R getCoreCodeBindInfoPage(Page page, CoreCodeBindInfo coreCodeBindInfo) {
        return R.ok(coreCodeBindInfoService.page(page, Wrappers.query(coreCodeBindInfo)));
    }


    /**
     * 通过id查询静态码绑定关系表
     * @param storeId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{storeId}" )
    @PreAuthorize("@pms.hasPermission('core_corecodebindinfo_view')" )
    public R getById(@PathVariable("storeId" ) String storeId) {
        return R.ok(coreCodeBindInfoService.getById(storeId));
    }

    /**
     * 新增静态码绑定关系表
     * @param coreCodeBindInfo 静态码绑定关系表
     * @return R
     */
    @ApiOperation(value = "新增静态码绑定关系表", notes = "新增静态码绑定关系表")
    @SysLog("新增静态码绑定关系表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('core_corecodebindinfo_add')" )
    public R save(@RequestBody CoreCodeBindInfo coreCodeBindInfo) {
        return R.ok(coreCodeBindInfoService.save(coreCodeBindInfo));
    }

    /**
     * 修改静态码绑定关系表
     * @param coreCodeBindInfo 静态码绑定关系表
     * @return R
     */
    @ApiOperation(value = "修改静态码绑定关系表", notes = "修改静态码绑定关系表")
    @SysLog("修改静态码绑定关系表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('core_corecodebindinfo_edit')" )
    public R updateById(@RequestBody CoreCodeBindInfo coreCodeBindInfo) {
        return R.ok(coreCodeBindInfoService.updateById(coreCodeBindInfo));
    }

    /**
     * 通过id删除静态码绑定关系表
     * @param storeId id
     * @return R
     */
    @ApiOperation(value = "通过id删除静态码绑定关系表", notes = "通过id删除静态码绑定关系表")
    @SysLog("通过id删除静态码绑定关系表" )
    @DeleteMapping("/{storeId}" )
    @PreAuthorize("@pms.hasPermission('core_corecodebindinfo_del')" )
    public R removeById(@PathVariable String storeId) {
        return R.ok(coreCodeBindInfoService.removeById(storeId));
    }


    /**
     * 导出excel 表格
     * @param coreCodeBindInfo 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('core_corecodebindinfo_export')" )
    public List<CoreCodeBindInfo> export(CoreCodeBindInfo coreCodeBindInfo) {
        return coreCodeBindInfoService.list(Wrappers.query(coreCodeBindInfo));
    }
}
