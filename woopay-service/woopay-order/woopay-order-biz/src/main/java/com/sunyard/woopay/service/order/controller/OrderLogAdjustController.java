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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.service.order.dto.req.QueryOrderLogAdjustReqDto;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 订单调整记录表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:44
 */
@RestController
@AllArgsConstructor
@RequestMapping("/orderlogadjust" )
@Api(value = "orderlogadjust", tags = "订单调整记录表管理")
public class OrderLogAdjustController {

    private final  OrderLogAdjustService orderLogAdjustService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param queryOrderLogAdjustReqDto 订单调整记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('order_orderlogadjust_view')" )
	public R getOrderLogAdjustPage(Page page, QueryOrderLogAdjustReqDto queryOrderLogAdjustReqDto) {
		return R.ok(orderLogAdjustService.queryOrderLogAdjustPage(page,queryOrderLogAdjustReqDto));
	}


    /**
     * 通过id查询订单调整记录表
     * @param agjustId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{agjustId}" )
    @PreAuthorize("@pms.hasPermission('order_orderlogadjust_view')" )
    public R getById(@PathVariable("agjustId" ) String agjustId) {
        return R.ok(orderLogAdjustService.getById(agjustId));
    }

    /**
     * 新增订单调整记录表
     * @param orderLogAdjust 订单调整记录表
     * @return R
     */
    @ApiOperation(value = "新增订单调整记录表", notes = "新增订单调整记录表")
    @SysLog("新增订单调整记录表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('order_orderlogadjust_add')" )
    public R save(@RequestBody OrderLogAdjust orderLogAdjust) {
        return R.ok(orderLogAdjustService.save(orderLogAdjust));
    }

    /**
     * 修改订单调整记录表
     * @param orderLogAdjust 订单调整记录表
     * @return R
     */
    @ApiOperation(value = "修改订单调整记录表", notes = "修改订单调整记录表")
    @SysLog("修改订单调整记录表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('order_orderlogadjust_edit')" )
    public R updateById(@RequestBody OrderLogAdjust orderLogAdjust) {
        return R.ok(orderLogAdjustService.updateById(orderLogAdjust));
    }

    /**
     * 通过id删除订单调整记录表
     * @param agjustId id
     * @return R
     */
    @ApiOperation(value = "通过id删除订单调整记录表", notes = "通过id删除订单调整记录表")
    @SysLog("通过id删除订单调整记录表" )
    @DeleteMapping("/{agjustId}" )
    @PreAuthorize("@pms.hasPermission('order_orderlogadjust_del')" )
    public R removeById(@PathVariable String agjustId) {
        return R.ok(orderLogAdjustService.removeById(agjustId));
    }

}
