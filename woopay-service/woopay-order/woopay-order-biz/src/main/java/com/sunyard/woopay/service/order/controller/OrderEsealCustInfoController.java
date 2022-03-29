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
import com.sunyard.woopay.data.entity.OrderEsealCustInfo;
import com.sunyard.woopay.service.order.service.OrderEsealCustInfoService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户电子签章信息表
 *
 * @author pigx code generator
 * @date 2022-03-28 17:39:43
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/orderesealcustinfo" )
@Api(value = "orderesealcustinfo", tags = "客户电子签章信息表管理")
public class OrderEsealCustInfoController {

    private final OrderEsealCustInfoService orderEsealCustInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param orderEsealCustInfo 客户电子签章信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_orderesealcustinfo_view')" )
    public R getOrderEsealCustInfoPage(Page page, OrderEsealCustInfo orderEsealCustInfo) {
        return R.ok(orderEsealCustInfoService.page(page, Wrappers.query(orderEsealCustInfo)));
    }


    /**
     * 通过id查询客户电子签章信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_orderesealcustinfo_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(orderEsealCustInfoService.getById(id));
    }

    /**
     * 新增客户电子签章信息表
     * @param orderEsealCustInfo 客户电子签章信息表
     * @return R
     */
    @ApiOperation(value = "新增客户电子签章信息表", notes = "新增客户电子签章信息表")
    @SysLog("新增客户电子签章信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_orderesealcustinfo_add')" )
    public R save(@RequestBody OrderEsealCustInfo orderEsealCustInfo) {
        return R.ok(orderEsealCustInfoService.save(orderEsealCustInfo));
    }

    /**
     * 修改客户电子签章信息表
     * @param orderEsealCustInfo 客户电子签章信息表
     * @return R
     */
    @ApiOperation(value = "修改客户电子签章信息表", notes = "修改客户电子签章信息表")
    @SysLog("修改客户电子签章信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_orderesealcustinfo_edit')" )
    public R updateById(@RequestBody OrderEsealCustInfo orderEsealCustInfo) {
        return R.ok(orderEsealCustInfoService.updateById(orderEsealCustInfo));
    }

    /**
     * 通过id删除客户电子签章信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除客户电子签章信息表", notes = "通过id删除客户电子签章信息表")
    @SysLog("通过id删除客户电子签章信息表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_orderesealcustinfo_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(orderEsealCustInfoService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param orderEsealCustInfo 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_orderesealcustinfo_export')" )
    public List<OrderEsealCustInfo> export(OrderEsealCustInfo orderEsealCustInfo) {
        return orderEsealCustInfoService.list(Wrappers.query(orderEsealCustInfo));
    }
}
