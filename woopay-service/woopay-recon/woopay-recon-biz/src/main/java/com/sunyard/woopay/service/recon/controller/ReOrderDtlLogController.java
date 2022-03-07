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
import com.sunyard.woopay.data.entity.ReOrderDtlLog;
import com.sunyard.woopay.service.recon.service.ReOrderDtlLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单对账结果明细表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/reorderdtllog" )
@Api(value = "reorderdtllog", tags = "订单对账结果明细表管理")
public class ReOrderDtlLogController {

    private final  ReOrderDtlLogService reOrderDtlLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param reOrderDtlLog 订单对账结果明细表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('recon_reorderdtllog_view')" )
    public R getReOrderDtlLogPage(Page page, ReOrderDtlLog reOrderDtlLog) {
        return R.ok(reOrderDtlLogService.page(page, Wrappers.query(reOrderDtlLog)));
    }


    /**
     * 通过id查询订单对账结果明细表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('recon_reorderdtllog_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(reOrderDtlLogService.getById(id));
    }

    /**
     * 新增订单对账结果明细表
     * @param reOrderDtlLog 订单对账结果明细表
     * @return R
     */
    @ApiOperation(value = "新增订单对账结果明细表", notes = "新增订单对账结果明细表")
    @SysLog("新增订单对账结果明细表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('recon_reorderdtllog_add')" )
    public R save(@RequestBody ReOrderDtlLog reOrderDtlLog) {
        return R.ok(reOrderDtlLogService.save(reOrderDtlLog));
    }

    /**
     * 修改订单对账结果明细表
     * @param reOrderDtlLog 订单对账结果明细表
     * @return R
     */
    @ApiOperation(value = "修改订单对账结果明细表", notes = "修改订单对账结果明细表")
    @SysLog("修改订单对账结果明细表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('recon_reorderdtllog_edit')" )
    public R updateById(@RequestBody ReOrderDtlLog reOrderDtlLog) {
        return R.ok(reOrderDtlLogService.updateById(reOrderDtlLog));
    }

    /**
     * 通过id删除订单对账结果明细表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除订单对账结果明细表", notes = "通过id删除订单对账结果明细表")
    @SysLog("通过id删除订单对账结果明细表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('recon_reorderdtllog_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(reOrderDtlLogService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param reOrderDtlLog 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('recon_reorderdtllog_export')" )
    public List<ReOrderDtlLog> export(ReOrderDtlLog reOrderDtlLog) {
        return reOrderDtlLogService.list(Wrappers.query(reOrderDtlLog));
    }
}
