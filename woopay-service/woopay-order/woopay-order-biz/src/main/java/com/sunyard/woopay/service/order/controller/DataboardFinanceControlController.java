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
import com.sunyard.woopay.data.entity.DataboardFinanceControl;
import com.sunyard.woopay.service.order.service.DataboardFinanceControlService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 金融监控看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/databoardfinancecontrol" )
@Api(value = "databoardfinancecontrol", tags = "金融监控看板管理")
public class DataboardFinanceControlController {

    private final DataboardFinanceControlService databoardFinanceControlService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param databoardFinanceControl 金融监控看板
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_databoardfinancecontrol_view')" )
    public R getDataboardFinanceControlPage(Page page, DataboardFinanceControl databoardFinanceControl) {
        return R.ok(databoardFinanceControlService.page(page, Wrappers.query(databoardFinanceControl)));
    }


    /**
     * 通过id查询金融监控看板
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_databoardfinancecontrol_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(databoardFinanceControlService.getById(id));
    }

    /**
     * 新增金融监控看板
     * @param databoardFinanceControl 金融监控看板
     * @return R
     */
    @ApiOperation(value = "新增金融监控看板", notes = "新增金融监控看板")
    @SysLog("新增金融监控看板" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_databoardfinancecontrol_add')" )
    public R save(@RequestBody DataboardFinanceControl databoardFinanceControl) {
        return R.ok(databoardFinanceControlService.save(databoardFinanceControl));
    }

    /**
     * 修改金融监控看板
     * @param databoardFinanceControl 金融监控看板
     * @return R
     */
    @ApiOperation(value = "修改金融监控看板", notes = "修改金融监控看板")
    @SysLog("修改金融监控看板" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_databoardfinancecontrol_edit')" )
    public R updateById(@RequestBody DataboardFinanceControl databoardFinanceControl) {
        return R.ok(databoardFinanceControlService.updateById(databoardFinanceControl));
    }

    /**
     * 通过id删除金融监控看板
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除金融监控看板", notes = "通过id删除金融监控看板")
    @SysLog("通过id删除金融监控看板" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_databoardfinancecontrol_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(databoardFinanceControlService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param databoardFinanceControl 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_databoardfinancecontrol_export')" )
    public List<DataboardFinanceControl> export(DataboardFinanceControl databoardFinanceControl) {
        return databoardFinanceControlService.list(Wrappers.query(databoardFinanceControl));
    }
}
