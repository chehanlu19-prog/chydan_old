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
import com.sunyard.woopay.data.entity.ReTaskErrorLog;
import com.sunyard.woopay.service.recon.service.ReTaskErrorLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 对账任务执行异常记录表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/retaskerrorlog" )
@Api(value = "retaskerrorlog", tags = "对账任务执行异常记录表管理")
public class ReTaskErrorLogController {

    private final  ReTaskErrorLogService reTaskErrorLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param reTaskErrorLog 对账任务执行异常记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('recon_retaskerrorlog_view')" )
    public R getReTaskErrorLogPage(Page page, ReTaskErrorLog reTaskErrorLog) {
        return R.ok(reTaskErrorLogService.page(page, Wrappers.query(reTaskErrorLog)));
    }


    /**
     * 通过id查询对账任务执行异常记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('recon_retaskerrorlog_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(reTaskErrorLogService.getById(id));
    }

    /**
     * 新增对账任务执行异常记录表
     * @param reTaskErrorLog 对账任务执行异常记录表
     * @return R
     */
    @ApiOperation(value = "新增对账任务执行异常记录表", notes = "新增对账任务执行异常记录表")
    @SysLog("新增对账任务执行异常记录表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('recon_retaskerrorlog_add')" )
    public R save(@RequestBody ReTaskErrorLog reTaskErrorLog) {
        return R.ok(reTaskErrorLogService.save(reTaskErrorLog));
    }

    /**
     * 修改对账任务执行异常记录表
     * @param reTaskErrorLog 对账任务执行异常记录表
     * @return R
     */
    @ApiOperation(value = "修改对账任务执行异常记录表", notes = "修改对账任务执行异常记录表")
    @SysLog("修改对账任务执行异常记录表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('recon_retaskerrorlog_edit')" )
    public R updateById(@RequestBody ReTaskErrorLog reTaskErrorLog) {
        return R.ok(reTaskErrorLogService.updateById(reTaskErrorLog));
    }

    /**
     * 通过id删除对账任务执行异常记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除对账任务执行异常记录表", notes = "通过id删除对账任务执行异常记录表")
    @SysLog("通过id删除对账任务执行异常记录表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('recon_retaskerrorlog_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(reTaskErrorLogService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param reTaskErrorLog 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('recon_retaskerrorlog_export')" )
    public List<ReTaskErrorLog> export(ReTaskErrorLog reTaskErrorLog) {
        return reTaskErrorLogService.list(Wrappers.query(reTaskErrorLog));
    }
}
