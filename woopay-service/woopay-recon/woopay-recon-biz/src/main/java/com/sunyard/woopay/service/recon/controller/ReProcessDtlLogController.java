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

package com.sunyard.woopay.service.recon.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.data.entity.ReProcessDtlLog;
import com.sunyard.woopay.service.recon.service.ReProcessDtlLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 对账节点明细表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/reprocessdtllog" )
@Api(value = "reprocessdtllog", tags = "对账节点明细表管理")
public class ReProcessDtlLogController {

    private final ReProcessDtlLogService reProcessDtlLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param reProcessDtlLog 对账节点明细表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_reprocessdtllog_view')" )
    public R getReProcessDtlLogPage(Page page, ReProcessDtlLog reProcessDtlLog) {
        return R.ok(reProcessDtlLogService.page(page, Wrappers.query(reProcessDtlLog)));
    }


    /**
     * 通过id查询对账节点明细表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_reprocessdtllog_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(reProcessDtlLogService.getById(id));
    }

    /**
     * 新增对账节点明细表
     * @param reProcessDtlLog 对账节点明细表
     * @return R
     */
    @ApiOperation(value = "新增对账节点明细表", notes = "新增对账节点明细表")
    @SysLog("新增对账节点明细表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_reprocessdtllog_add')" )
    public R save(@RequestBody ReProcessDtlLog reProcessDtlLog) {
        return R.ok(reProcessDtlLogService.save(reProcessDtlLog));
    }

    /**
     * 修改对账节点明细表
     * @param reProcessDtlLog 对账节点明细表
     * @return R
     */
    @ApiOperation(value = "修改对账节点明细表", notes = "修改对账节点明细表")
    @SysLog("修改对账节点明细表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_reprocessdtllog_edit')" )
    public R updateById(@RequestBody ReProcessDtlLog reProcessDtlLog) {
        return R.ok(reProcessDtlLogService.updateById(reProcessDtlLog));
    }

    /**
     * 通过id删除对账节点明细表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除对账节点明细表", notes = "通过id删除对账节点明细表")
    @SysLog("通过id删除对账节点明细表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_reprocessdtllog_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(reProcessDtlLogService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param reProcessDtlLog 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_reprocessdtllog_export')" )
    public List<ReProcessDtlLog> export(ReProcessDtlLog reProcessDtlLog) {
        return reProcessDtlLogService.list(Wrappers.query(reProcessDtlLog));
    }
}
