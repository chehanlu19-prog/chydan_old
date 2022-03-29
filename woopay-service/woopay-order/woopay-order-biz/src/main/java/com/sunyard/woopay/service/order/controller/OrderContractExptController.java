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
import com.sunyard.woopay.data.entity.OrderContractExpt;
import com.sunyard.woopay.service.order.service.OrderContractExptService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 异常处理表
 *
 * @author pigx code generator
 * @date 2022-03-29 10:29:16
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/ordercontractexpt" )
@Api(value = "ordercontractexpt", tags = "异常处理表管理")
public class OrderContractExptController {

    private final OrderContractExptService orderContractExptService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param orderContractExpt 异常处理表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_ordercontractexpt_view')" )
    public R getOrderContractExptPage(Page page, OrderContractExpt orderContractExpt) {
        return R.ok(orderContractExptService.page(page, Wrappers.query(orderContractExpt)));
    }


    /**
     * 通过id查询异常处理表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_ordercontractexpt_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(orderContractExptService.getById(id));
    }

    /**
     * 新增异常处理表
     * @param orderContractExpt 异常处理表
     * @return R
     */
    @ApiOperation(value = "新增异常处理表", notes = "新增异常处理表")
    @SysLog("新增异常处理表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_ordercontractexpt_add')" )
    public R save(@RequestBody OrderContractExpt orderContractExpt) {
        return R.ok(orderContractExptService.save(orderContractExpt));
    }

    /**
     * 修改异常处理表
     * @param orderContractExpt 异常处理表
     * @return R
     */
    @ApiOperation(value = "修改异常处理表", notes = "修改异常处理表")
    @SysLog("修改异常处理表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_ordercontractexpt_edit')" )
    public R updateById(@RequestBody OrderContractExpt orderContractExpt) {
        return R.ok(orderContractExptService.updateById(orderContractExpt));
    }

    /**
     * 通过id删除异常处理表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除异常处理表", notes = "通过id删除异常处理表")
    @SysLog("通过id删除异常处理表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_ordercontractexpt_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(orderContractExptService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param orderContractExpt 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_ordercontractexpt_export')" )
    public List<OrderContractExpt> export(OrderContractExpt orderContractExpt) {
        return orderContractExptService.list(Wrappers.query(orderContractExpt));
    }
}
