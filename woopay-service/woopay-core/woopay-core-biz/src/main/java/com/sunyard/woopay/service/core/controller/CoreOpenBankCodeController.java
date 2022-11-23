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
import com.sunyard.woopay.data.entity.CoreOpenBankCode;
import com.sunyard.woopay.service.core.service.CoreOpenBankCodeService;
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
 * 银行编码表
 *
 * @author pigx code generator
 * @date 2022-01-18 19:35:31
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/coreopenbankcode")
@Api(value = "coreopenbankcode", tags = "银行编码表管理")
public class CoreOpenBankCodeController {

    private final CoreOpenBankCodeService coreOpenBankCodeService;

    /**
     * 分页查询
     *
     * @param page             分页对象
     * @param coreOpenBankCode 银行编码表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    @PreAuthorize("@pms.hasPermission('data_coreopenbankcode_view')")
    public R getCoreOpenBankCodePage(Page page, CoreOpenBankCode coreOpenBankCode) {
        return R.ok(coreOpenBankCodeService.page(page, Wrappers.query(coreOpenBankCode)));
    }


    /**
     * 通过id查询银行编码表
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}")
    @PreAuthorize("@pms.hasPermission('data_coreopenbankcode_view')")
    public R getById(@PathVariable("id") String id) {
        return R.ok(coreOpenBankCodeService.getById(id));
    }

    /**
     * 新增银行编码表
     *
     * @param coreOpenBankCode 银行编码表
     * @return R
     */
    @ApiOperation(value = "新增银行编码表", notes = "新增银行编码表")
    @SysLog("新增银行编码表")
    @PostMapping
    @PreAuthorize("@pms.hasPermission('data_coreopenbankcode_add')")
    public R save(@RequestBody CoreOpenBankCode coreOpenBankCode) {
        return R.ok(coreOpenBankCodeService.save(coreOpenBankCode));
    }

    /**
     * 修改银行编码表
     *
     * @param coreOpenBankCode 银行编码表
     * @return R
     */
    @ApiOperation(value = "修改银行编码表", notes = "修改银行编码表")
    @SysLog("修改银行编码表")
    @PutMapping
    @PreAuthorize("@pms.hasPermission('data_coreopenbankcode_edit')")
    public R updateById(@RequestBody CoreOpenBankCode coreOpenBankCode) {
        return R.ok(coreOpenBankCodeService.updateById(coreOpenBankCode));
    }

    /**
     * 通过id删除银行编码表
     *
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除银行编码表", notes = "通过id删除银行编码表")
    @SysLog("通过id删除银行编码表")
    @DeleteMapping("/{id}")
    @PreAuthorize("@pms.hasPermission('data_coreopenbankcode_del')")
    public R removeById(@PathVariable String id) {
        return R.ok(coreOpenBankCodeService.removeById(id));
    }


    /**
     * 导出excel 表格
     *
     * @param coreOpenBankCode 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('data_coreopenbankcode_export')")
    public List<CoreOpenBankCode> export(CoreOpenBankCode coreOpenBankCode) {
        return coreOpenBankCodeService.list(Wrappers.query(coreOpenBankCode));
    }
}
