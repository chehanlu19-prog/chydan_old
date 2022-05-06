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
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.data.entity.DataboardMchDetail;
import com.sunyard.woopay.service.order.service.DataboardMchDetailService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商户明细看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/databoardmchdetail" )
@Api(value = "databoardmchdetail", tags = "商户明细看板管理")
public class DataboardMchDetailController {

    private final DataboardMchDetailService databoardMchDetailService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param databoardMchDetail 商户明细看板
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_databoardmchdetail_view')" )
    public R getDataboardMchDetailPage(Page page, DataboardMchDetail databoardMchDetail) {
        return R.ok(databoardMchDetailService.page(page, Wrappers.query(databoardMchDetail)));
    }


    /**
     * 通过id查询商户明细看板
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_databoardmchdetail_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(databoardMchDetailService.getById(id));
    }

    /**
     * 新增商户明细看板
     * @param databoardMchDetail 商户明细看板
     * @return R
     */
    @ApiOperation(value = "新增商户明细看板", notes = "新增商户明细看板")
    @SysLog("新增商户明细看板" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_databoardmchdetail_add')" )
    public R save(@RequestBody DataboardMchDetail databoardMchDetail) {
        return R.ok(databoardMchDetailService.save(databoardMchDetail));
    }

    /**
     * 修改商户明细看板
     * @param databoardMchDetail 商户明细看板
     * @return R
     */
    @ApiOperation(value = "修改商户明细看板", notes = "修改商户明细看板")
    @SysLog("修改商户明细看板" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_databoardmchdetail_edit')" )
    public R updateById(@RequestBody DataboardMchDetail databoardMchDetail) {
        return R.ok(databoardMchDetailService.updateById(databoardMchDetail));
    }

    /**
     * 通过id删除商户明细看板
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除商户明细看板", notes = "通过id删除商户明细看板")
    @SysLog("通过id删除商户明细看板" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_databoardmchdetail_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(databoardMchDetailService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param databoardMchDetail 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_databoardmchdetail_export')" )
    public List<DataboardMchDetail> export(DataboardMchDetail databoardMchDetail) {
        return databoardMchDetailService.list(Wrappers.query(databoardMchDetail));
    }
}
