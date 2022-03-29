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

import com.sunyard.woopay.data.entity.ContractTempletInfo;
import com.sunyard.woopay.service.order.service.ContractTempletInfoService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资方模板表
 *
 * @author pigx code generator
 * @date 2022-03-29 10:29:16
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/contracttempletinfo" )
@Api(value = "contracttempletinfo", tags = "资方模板表管理")
public class ContractTempletInfoController {

    private final ContractTempletInfoService contractTempletInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param contractTempletInfo 资方模板表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_contracttempletinfo_view')" )
    public R getContractTempletInfoPage(Page page, ContractTempletInfo contractTempletInfo) {
        return R.ok(contractTempletInfoService.page(page, Wrappers.query(contractTempletInfo)));
    }


    /**
     * 通过id查询资方模板表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_contracttempletinfo_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(contractTempletInfoService.getById(id));
    }

    /**
     * 新增资方模板表
     * @param contractTempletInfo 资方模板表
     * @return R
     */
    @ApiOperation(value = "新增资方模板表", notes = "新增资方模板表")
    @SysLog("新增资方模板表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_contracttempletinfo_add')" )
    public R save(@RequestBody ContractTempletInfo contractTempletInfo) {
        return R.ok(contractTempletInfoService.save(contractTempletInfo));
    }

    /**
     * 修改资方模板表
     * @param contractTempletInfo 资方模板表
     * @return R
     */
    @ApiOperation(value = "修改资方模板表", notes = "修改资方模板表")
    @SysLog("修改资方模板表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_contracttempletinfo_edit')" )
    public R updateById(@RequestBody ContractTempletInfo contractTempletInfo) {
        return R.ok(contractTempletInfoService.updateById(contractTempletInfo));
    }

    /**
     * 通过id删除资方模板表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除资方模板表", notes = "通过id删除资方模板表")
    @SysLog("通过id删除资方模板表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_contracttempletinfo_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(contractTempletInfoService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param contractTempletInfo 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_contracttempletinfo_export')" )
    public List<ContractTempletInfo> export(ContractTempletInfo contractTempletInfo) {
        return contractTempletInfoService.list(Wrappers.query(contractTempletInfo));
    }
}
