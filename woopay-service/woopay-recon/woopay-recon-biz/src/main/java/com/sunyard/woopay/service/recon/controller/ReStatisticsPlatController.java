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
import com.sunyard.woopay.data.entity.ReStatisticsPlat;
import com.sunyard.woopay.service.recon.service.ReStatisticsPlatService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 平台账务统计数据表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/restatisticsplat" )
@Api(value = "restatisticsplat", tags = "平台账务统计数据表管理")
public class ReStatisticsPlatController {

    private final  ReStatisticsPlatService reStatisticsPlatService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param reStatisticsPlat 平台账务统计数据表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('recon_restatisticsplat_view')" )
    public R getReStatisticsPlatPage(Page page, ReStatisticsPlat reStatisticsPlat) {
        return R.ok(reStatisticsPlatService.page(page, Wrappers.query(reStatisticsPlat)));
    }


    /**
     * 通过id查询平台账务统计数据表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('recon_restatisticsplat_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(reStatisticsPlatService.getById(id));
    }

    /**
     * 新增平台账务统计数据表
     * @param reStatisticsPlat 平台账务统计数据表
     * @return R
     */
    @ApiOperation(value = "新增平台账务统计数据表", notes = "新增平台账务统计数据表")
    @SysLog("新增平台账务统计数据表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('recon_restatisticsplat_add')" )
    public R save(@RequestBody ReStatisticsPlat reStatisticsPlat) {
        return R.ok(reStatisticsPlatService.save(reStatisticsPlat));
    }

    /**
     * 修改平台账务统计数据表
     * @param reStatisticsPlat 平台账务统计数据表
     * @return R
     */
    @ApiOperation(value = "修改平台账务统计数据表", notes = "修改平台账务统计数据表")
    @SysLog("修改平台账务统计数据表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('recon_restatisticsplat_edit')" )
    public R updateById(@RequestBody ReStatisticsPlat reStatisticsPlat) {
        return R.ok(reStatisticsPlatService.updateById(reStatisticsPlat));
    }

    /**
     * 通过id删除平台账务统计数据表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除平台账务统计数据表", notes = "通过id删除平台账务统计数据表")
    @SysLog("通过id删除平台账务统计数据表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('recon_restatisticsplat_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(reStatisticsPlatService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param reStatisticsPlat 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('recon_restatisticsplat_export')" )
    public List<ReStatisticsPlat> export(ReStatisticsPlat reStatisticsPlat) {
        return reStatisticsPlatService.list(Wrappers.query(reStatisticsPlat));
    }
}
