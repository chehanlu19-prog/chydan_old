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

package com.sunyard.woopay.credit.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.credit.entity.CrUserQuotaLog;
import com.sunyard.woopay.credit.service.CrUserQuotaLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 
 *
 * @author li.xiang
 * @date 2022-02-22 15:20:40
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/cruserquotalog" )
@Api(value = "cruserquotalog", tags = "管理")
public class CrUserQuotaLogController {

    private final  CrUserQuotaLogService crUserQuotaLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param crUserQuotaLog 
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_cruserquotalog_view')" )
    public R getCrUserQuotaLogPage(Page page, CrUserQuotaLog crUserQuotaLog) {
        return R.ok(crUserQuotaLogService.page(page, Wrappers.query(crUserQuotaLog)));
    }


    /**
     * 通过id查询
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_cruserquotalog_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(crUserQuotaLogService.getById(id));
    }

    /**
     * 新增
     * @param crUserQuotaLog 
     * @return R
     */
    @ApiOperation(value = "新增", notes = "新增")
    @SysLog("新增" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_cruserquotalog_add')" )
    public R save(@RequestBody CrUserQuotaLog crUserQuotaLog) {
        return R.ok(crUserQuotaLogService.save(crUserQuotaLog));
    }

    /**
     * 修改
     * @param crUserQuotaLog 
     * @return R
     */
    @ApiOperation(value = "修改", notes = "修改")
    @SysLog("修改" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_cruserquotalog_edit')" )
    public R updateById(@RequestBody CrUserQuotaLog crUserQuotaLog) {
        return R.ok(crUserQuotaLogService.updateById(crUserQuotaLog));
    }

    /**
     * 通过id删除
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除", notes = "通过id删除")
    @SysLog("通过id删除" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_cruserquotalog_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(crUserQuotaLogService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param crUserQuotaLog 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_cruserquotalog_export')" )
    public List<CrUserQuotaLog> export(CrUserQuotaLog crUserQuotaLog) {
        return crUserQuotaLogService.list(Wrappers.query(crUserQuotaLog));
    }
}
