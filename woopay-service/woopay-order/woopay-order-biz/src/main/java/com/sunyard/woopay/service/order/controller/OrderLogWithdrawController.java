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
import com.sunyard.woopay.service.order.entity.OrderLogWithdraw;
import com.sunyard.woopay.service.order.service.OrderLogWithdrawService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 提现订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-22 16:05:11
 */
@RestController
@AllArgsConstructor
@RequestMapping("/orderlogwithdraw" )
@Api(value = "orderlogwithdraw", tags = "提现订单流水表管理")
public class OrderLogWithdrawController {

    private final  OrderLogWithdrawService orderLogWithdrawService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param orderLogWithdraw 提现订单流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('order_orderlogwithdraw_view')" )
    public R getOrderLogWithdrawPage(Page page, OrderLogWithdraw orderLogWithdraw) {
        return R.ok(orderLogWithdrawService.page(page, Wrappers.query(orderLogWithdraw)));
    }


    /**
     * 通过id查询提现订单流水表
     * @param orderId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{orderId}" )
    @PreAuthorize("@pms.hasPermission('order_orderlogwithdraw_view')" )
    public R getById(@PathVariable("orderId" ) String orderId) {
        return R.ok(orderLogWithdrawService.getById(orderId));
    }

    /**
     * 新增提现订单流水表
     * @param orderLogWithdraw 提现订单流水表
     * @return R
     */
    @ApiOperation(value = "新增提现订单流水表", notes = "新增提现订单流水表")
    @SysLog("新增提现订单流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('order_orderlogwithdraw_add')" )
    public R save(@RequestBody OrderLogWithdraw orderLogWithdraw) {
        return R.ok(orderLogWithdrawService.save(orderLogWithdraw));
    }

    /**
     * 修改提现订单流水表
     * @param orderLogWithdraw 提现订单流水表
     * @return R
     */
    @ApiOperation(value = "修改提现订单流水表", notes = "修改提现订单流水表")
    @SysLog("修改提现订单流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('order_orderlogwithdraw_edit')" )
    public R updateById(@RequestBody OrderLogWithdraw orderLogWithdraw) {
        return R.ok(orderLogWithdrawService.updateById(orderLogWithdraw));
    }

    /**
     * 通过id删除提现订单流水表
     * @param orderId id
     * @return R
     */
    @ApiOperation(value = "通过id删除提现订单流水表", notes = "通过id删除提现订单流水表")
    @SysLog("通过id删除提现订单流水表" )
    @DeleteMapping("/{orderId}" )
    @PreAuthorize("@pms.hasPermission('order_orderlogwithdraw_del')" )
    public R removeById(@PathVariable String orderId) {
        return R.ok(orderLogWithdrawService.removeById(orderId));
    }

}
