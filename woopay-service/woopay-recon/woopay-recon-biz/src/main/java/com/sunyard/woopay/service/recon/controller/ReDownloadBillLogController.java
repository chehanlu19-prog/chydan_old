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
import com.sunyard.woopay.data.entity.ReDownloadBillLog;
import com.sunyard.woopay.service.recon.service.ReDownloadBillLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 对账单文件下载记录表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/redownloadbilllog" )
@Api(value = "redownloadbilllog", tags = "对账单文件下载记录表管理")
public class ReDownloadBillLogController {

    private final  ReDownloadBillLogService reDownloadBillLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param reDownloadBillLog 对账单文件下载记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('recon_redownloadbilllog_view')" )
    public R getReDownloadBillLogPage(Page page, ReDownloadBillLog reDownloadBillLog) {
        return R.ok(reDownloadBillLogService.page(page, Wrappers.query(reDownloadBillLog)));
    }


    /**
     * 通过id查询对账单文件下载记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('recon_redownloadbilllog_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(reDownloadBillLogService.getById(id));
    }

    /**
     * 新增对账单文件下载记录表
     * @param reDownloadBillLog 对账单文件下载记录表
     * @return R
     */
    @ApiOperation(value = "新增对账单文件下载记录表", notes = "新增对账单文件下载记录表")
    @SysLog("新增对账单文件下载记录表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('recon_redownloadbilllog_add')" )
    public R save(@RequestBody ReDownloadBillLog reDownloadBillLog) {
        return R.ok(reDownloadBillLogService.save(reDownloadBillLog));
    }

    /**
     * 修改对账单文件下载记录表
     * @param reDownloadBillLog 对账单文件下载记录表
     * @return R
     */
    @ApiOperation(value = "修改对账单文件下载记录表", notes = "修改对账单文件下载记录表")
    @SysLog("修改对账单文件下载记录表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('recon_redownloadbilllog_edit')" )
    public R updateById(@RequestBody ReDownloadBillLog reDownloadBillLog) {
        return R.ok(reDownloadBillLogService.updateById(reDownloadBillLog));
    }

    /**
     * 通过id删除对账单文件下载记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除对账单文件下载记录表", notes = "通过id删除对账单文件下载记录表")
    @SysLog("通过id删除对账单文件下载记录表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('recon_redownloadbilllog_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(reDownloadBillLogService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param reDownloadBillLog 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('recon_redownloadbilllog_export')" )
    public List<ReDownloadBillLog> export(ReDownloadBillLog reDownloadBillLog) {
        return reDownloadBillLogService.list(Wrappers.query(reDownloadBillLog));
    }
}
