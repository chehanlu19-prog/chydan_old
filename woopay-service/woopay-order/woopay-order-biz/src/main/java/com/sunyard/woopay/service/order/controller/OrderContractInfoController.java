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

import com.sunyard.woopay.data.entity.OrderContractInfo;
import com.sunyard.woopay.service.order.service.OrderContractInfoService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 合同订单表
 *
 * @author pigx code order
 * @date 2022-03-29 10:29:16
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/ordercontractinfo" )
@Api(value = "ordercontractinfo", tags = "合同订单表管理")
public class OrderContractInfoController {

    private final OrderContractInfoService orderContractInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param orderContractInfo 合同订单表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('order_ordercontractinfo_view')" )
    public R getOrderContractInfoPage(Page page, OrderContractInfo orderContractInfo) {
        return R.ok(orderContractInfoService.page(page, Wrappers.query(orderContractInfo)));
    }


    /**
     * 通过id查询合同订单表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('order_ordercontractinfo_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(orderContractInfoService.getById(id));
    }

    /**
     * 新增合同订单表
     * @param orderContractInfo 合同订单表
     * @return R
     */
    @ApiOperation(value = "新增合同订单表", notes = "新增合同订单表")
    @SysLog("新增合同订单表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('order_ordercontractinfo_add')" )
    public R save(@RequestBody OrderContractInfo orderContractInfo) {
        return R.ok(orderContractInfoService.save(orderContractInfo));
    }

    /**
     * 修改合同订单表
     * @param orderContractInfo 合同订单表
     * @return R
     */
    @ApiOperation(value = "修改合同订单表", notes = "修改合同订单表")
    @SysLog("修改合同订单表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('order_ordercontractinfo_edit')" )
    public R updateById(@RequestBody OrderContractInfo orderContractInfo) {
        return R.ok(orderContractInfoService.updateById(orderContractInfo));
    }

    /**
     * 通过id删除合同订单表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除合同订单表", notes = "通过id删除合同订单表")
    @SysLog("通过id删除合同订单表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('order_ordercontractinfo_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(orderContractInfoService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param orderContractInfo 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('order_ordercontractinfo_export')" )
    public List<OrderContractInfo> export(OrderContractInfo orderContractInfo) {
        return orderContractInfoService.list(Wrappers.query(orderContractInfo));
    }

    /**
     * 分页查询-资方-查协议
     * @param page 分页对象
     * @param orderContractInfo 合同订单表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/contract/queryByFunder" )
    @PreAuthorize("@pms.hasPermission('order_ordercontractinfo_view')" )
    public R queryByFunder(Page page, OrderContractInfo orderContractInfo) {
        return R.ok(orderContractInfoService.page(page, Wrappers.query(orderContractInfo)));
    }

    /**
     * 分页查询-商户-查协议
     * @param page 分页对象
     * @param orderContractInfo 合同订单表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/contract/queryByMerchant" )
    @PreAuthorize("@pms.hasPermission('order_ordercontractinfo_view')" )
    public R queryByMerchant(Page page, OrderContractInfo orderContractInfo) {
        return R.ok(orderContractInfoService.page(page, Wrappers.query(orderContractInfo)));
    }
}
