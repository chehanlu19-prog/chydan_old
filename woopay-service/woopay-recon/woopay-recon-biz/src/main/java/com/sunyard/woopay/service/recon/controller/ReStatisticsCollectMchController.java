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
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.data.entity.ReStatisticsCollectMch;
import com.sunyard.woopay.service.recon.service.ReStatisticsCollectMchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商户账务汇总统计数据表
 *
 * @author pigx code generator
 * @date 2022-04-08 16:57:12
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/restatisticscollectmch" )
@Api(value = "restatisticscollectmch", tags = "商户账务汇总统计数据表管理")
public class ReStatisticsCollectMchController {

    private final ReStatisticsCollectMchService reStatisticsCollectMchService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param reStatisticsCollectMch 商户账务汇总统计数据表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('data_restatisticscollectmch_view')" )
    public R getReStatisticsCollectMchPage(Page page, ReStatisticsCollectMch reStatisticsCollectMch) {
        return R.ok(reStatisticsCollectMchService.page(page, Wrappers.query(reStatisticsCollectMch)));
    }


    /**
     * 通过id查询商户账务汇总统计数据表
     * @param collectDataId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{collectDataId}" )
    @PreAuthorize("@pms.hasPermission('data_restatisticscollectmch_view')" )
    public R getById(@PathVariable("collectDataId" ) String collectDataId) {
        return R.ok(reStatisticsCollectMchService.getById(collectDataId));
    }

    /**
     * 新增商户账务汇总统计数据表
     * @param reStatisticsCollectMch 商户账务汇总统计数据表
     * @return R
     */
    @ApiOperation(value = "新增商户账务汇总统计数据表", notes = "新增商户账务汇总统计数据表")
    @SysLog("新增商户账务汇总统计数据表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('data_restatisticscollectmch_add')" )
    public R save(@RequestBody ReStatisticsCollectMch reStatisticsCollectMch) {
        return R.ok(reStatisticsCollectMchService.save(reStatisticsCollectMch));
    }

    /**
     * 修改商户账务汇总统计数据表
     * @param reStatisticsCollectMch 商户账务汇总统计数据表
     * @return R
     */
    @ApiOperation(value = "修改商户账务汇总统计数据表", notes = "修改商户账务汇总统计数据表")
    @SysLog("修改商户账务汇总统计数据表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('data_restatisticscollectmch_edit')" )
    public R updateById(@RequestBody ReStatisticsCollectMch reStatisticsCollectMch) {
        return R.ok(reStatisticsCollectMchService.updateById(reStatisticsCollectMch));
    }

    /**
     * 通过id删除商户账务汇总统计数据表
     * @param collectDataId id
     * @return R
     */
    @ApiOperation(value = "通过id删除商户账务汇总统计数据表", notes = "通过id删除商户账务汇总统计数据表")
    @SysLog("通过id删除商户账务汇总统计数据表" )
    @DeleteMapping("/{collectDataId}" )
    @PreAuthorize("@pms.hasPermission('data_restatisticscollectmch_del')" )
    public R removeById(@PathVariable String collectDataId) {
        return R.ok(reStatisticsCollectMchService.removeById(collectDataId));
    }


    /**
     * 导出excel 表格
     * @param reStatisticsCollectMch 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('data_restatisticscollectmch_export')" )
    public List<ReStatisticsCollectMch> export(ReStatisticsCollectMch reStatisticsCollectMch) {
        return reStatisticsCollectMchService.list(Wrappers.query(reStatisticsCollectMch));
    }
}
