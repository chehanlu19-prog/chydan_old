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
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单支付通道流水表
 *
 * @author li.xiang
 * @date 2021-11-30 12:08:21
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/orderloggallery" )
@Api(value = "orderloggallery", tags = "订单支付通道流水表管理")
public class OrderLogGalleryController {

    private final  OrderLogGalleryService orderLogGalleryService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param orderLogGallery 订单支付通道流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_orderloggallery_view')" )
    public R getOrderLogGalleryPage(Page page, OrderLogGallery orderLogGallery) {
        return R.ok(orderLogGalleryService.page(page, Wrappers.query(orderLogGallery)));
    }


    /**
     * 通过id查询订单支付通道流水表
     * @param galleryOrderId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{galleryOrderId}" )
    @PreAuthorize("@pms.hasPermission('generator_orderloggallery_view')" )
    public R getById(@PathVariable("galleryOrderId" ) String galleryOrderId) {
        return R.ok(orderLogGalleryService.getById(galleryOrderId));
    }

    /**
     * 新增订单支付通道流水表
     * @param orderLogGallery 订单支付通道流水表
     * @return R
     */
    @ApiOperation(value = "新增订单支付通道流水表", notes = "新增订单支付通道流水表")
    @SysLog("新增订单支付通道流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_orderloggallery_add')" )
    public R save(@RequestBody OrderLogGallery orderLogGallery) {
        return R.ok(orderLogGalleryService.save(orderLogGallery));
    }

    /**
     * 修改订单支付通道流水表
     * @param orderLogGallery 订单支付通道流水表
     * @return R
     */
    @ApiOperation(value = "修改订单支付通道流水表", notes = "修改订单支付通道流水表")
    @SysLog("修改订单支付通道流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_orderloggallery_edit')" )
    public R updateById(@RequestBody OrderLogGallery orderLogGallery) {
        return R.ok(orderLogGalleryService.updateById(orderLogGallery));
    }

    /**
     * 通过id删除订单支付通道流水表
     * @param galleryOrderId id
     * @return R
     */
    @ApiOperation(value = "通过id删除订单支付通道流水表", notes = "通过id删除订单支付通道流水表")
    @SysLog("通过id删除订单支付通道流水表" )
    @DeleteMapping("/{galleryOrderId}" )
    @PreAuthorize("@pms.hasPermission('generator_orderloggallery_del')" )
    public R removeById(@PathVariable String galleryOrderId) {
        return R.ok(orderLogGalleryService.removeById(galleryOrderId));
    }


    /**
     * 导出excel 表格
     * @param orderLogGallery 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_orderloggallery_export')" )
    public List<OrderLogGallery> export(OrderLogGallery orderLogGallery) {
        return orderLogGalleryService.list(Wrappers.query(orderLogGallery));
    }
}
