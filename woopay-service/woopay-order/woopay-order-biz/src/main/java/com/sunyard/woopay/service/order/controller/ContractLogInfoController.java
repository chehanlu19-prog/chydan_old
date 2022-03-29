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

package com.sunyard.woopay.service.order.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.data.entity.ContractLogInfo;
import com.sunyard.woopay.service.order.service.ContractLogInfoService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 请求日志表
 *
 * @author pigx code generator
 * @date 2022-03-29 10:29:17
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/contractloginfo" )
@Api(value = "contractloginfo", tags = "请求日志表管理")
public class ContractLogInfoController {

    private final ContractLogInfoService contractLogInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param contractLogInfo 请求日志表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_contractloginfo_view')" )
    public R getContractLogInfoPage(Page page, ContractLogInfo contractLogInfo) {
        return R.ok(contractLogInfoService.page(page, Wrappers.query(contractLogInfo)));
    }


    /**
     * 通过id查询请求日志表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_contractloginfo_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(contractLogInfoService.getById(id));
    }

    /**
     * 新增请求日志表
     * @param contractLogInfo 请求日志表
     * @return R
     */
    @ApiOperation(value = "新增请求日志表", notes = "新增请求日志表")
    @SysLog("新增请求日志表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_contractloginfo_add')" )
    public R save(@RequestBody ContractLogInfo contractLogInfo) {
        return R.ok(contractLogInfoService.save(contractLogInfo));
    }

    /**
     * 修改请求日志表
     * @param contractLogInfo 请求日志表
     * @return R
     */
    @ApiOperation(value = "修改请求日志表", notes = "修改请求日志表")
    @SysLog("修改请求日志表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_contractloginfo_edit')" )
    public R updateById(@RequestBody ContractLogInfo contractLogInfo) {
        return R.ok(contractLogInfoService.updateById(contractLogInfo));
    }

    /**
     * 通过id删除请求日志表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除请求日志表", notes = "通过id删除请求日志表")
    @SysLog("通过id删除请求日志表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_contractloginfo_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(contractLogInfoService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param contractLogInfo 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_contractloginfo_export')" )
    public List<ContractLogInfo> export(ContractLogInfo contractLogInfo) {
        return contractLogInfoService.list(Wrappers.query(contractLogInfo));
    }
}
