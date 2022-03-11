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
import com.sunyard.woopay.data.entity.ReStatisticsFund;
import com.sunyard.woopay.service.recon.service.ReStatisticsFundService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资方账务统计数据表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/restatisticsfund" )
@Api(value = "restatisticsfund", tags = "资方账务统计数据表管理")
public class ReStatisticsFundController {

    private final  ReStatisticsFundService reStatisticsFundService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param reStatisticsFund 资方账务统计数据表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('recon_restatisticsfund_view')" )
    public R getReStatisticsFundPage(Page page, ReStatisticsFund reStatisticsFund) {
        return R.ok(reStatisticsFundService.page(page, Wrappers.query(reStatisticsFund)));
    }


    /**
     * 通过id查询资方账务统计数据表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('recon_restatisticsfund_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(reStatisticsFundService.getById(id));
    }

    /**
     * 新增资方账务统计数据表
     * @param reStatisticsFund 资方账务统计数据表
     * @return R
     */
    @ApiOperation(value = "新增资方账务统计数据表", notes = "新增资方账务统计数据表")
    @SysLog("新增资方账务统计数据表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('recon_restatisticsfund_add')" )
    public R save(@RequestBody ReStatisticsFund reStatisticsFund) {
        return R.ok(reStatisticsFundService.save(reStatisticsFund));
    }

    /**
     * 修改资方账务统计数据表
     * @param reStatisticsFund 资方账务统计数据表
     * @return R
     */
    @ApiOperation(value = "修改资方账务统计数据表", notes = "修改资方账务统计数据表")
    @SysLog("修改资方账务统计数据表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('recon_restatisticsfund_edit')" )
    public R updateById(@RequestBody ReStatisticsFund reStatisticsFund) {
        return R.ok(reStatisticsFundService.updateById(reStatisticsFund));
    }

    /**
     * 通过id删除资方账务统计数据表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除资方账务统计数据表", notes = "通过id删除资方账务统计数据表")
    @SysLog("通过id删除资方账务统计数据表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('recon_restatisticsfund_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(reStatisticsFundService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param reStatisticsFund 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('recon_restatisticsfund_export')" )
    public List<ReStatisticsFund> export(ReStatisticsFund reStatisticsFund) {
        return reStatisticsFundService.list(Wrappers.query(reStatisticsFund));
    }
}
