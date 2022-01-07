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
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.dto.req.QueryOrderLogRePayReqDto;
import com.sunyard.woopay.service.order.service.OrderLogRePayService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 还款订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:56
 */
@RestController
@AllArgsConstructor
@RequestMapping("/orderlogrepay" )
@Api(value = "orderlogrepay", tags = "还款订单流水表管理")
public class OrderLogRePayController {

    private final OrderLogRePayService orderLogRePayService;

    /**
     * 分页查询(平台)
     * @param page 分页对象
     * @param queryOrderLogPayReqDto 支付订单流水表查询条件
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('order_orderlogrepay_view')" )
    public R getOrderLogRePayPage(Page page, QueryOrderLogRePayReqDto queryOrderLogRePayReqDto) {
        return R.ok(orderLogRePayService.queryOrderLogRePayPage(page,queryOrderLogRePayReqDto));
    }

	/**
	 * 分页查询(商户)
	 * @param page 分页对象
	 * @param queryOrderLogPayReqDto 支付订单流水表查询条件
	 * @return
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@GetMapping("/pageM" )
	@PreAuthorize("@pms.hasPermission('order_orderlogrepayM_view')" )
	public R getOrderLogRePayPageM(Page page, QueryOrderLogRePayReqDto queryOrderLogRePayReqDto) {
		return orderLogRePayService.queryOrderLogRePayPageM(page,queryOrderLogRePayReqDto);
	}


    /**
     * 通过id查询支付订单流水表
     * @param orderId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{orderId}" )
    @PreAuthorize("@pms.hasPermission('order_orderlogrepay_view')" )
    public R getById(@PathVariable("orderId" ) String orderId) {
        return R.ok(orderLogRePayService.getById(orderId));
    }

    /**
     * 新增还款订单流水表
     * @param orderLogPay 支付订单流水表
     * @return R
     */
    @ApiOperation(value = "新增还款订单流水表", notes = "新增还款订单流水表")
    @SysLog("新增还款订单流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('order_orderlogrepay_add')" )
    public R save(@RequestBody OrderLogPay orderLogPay) {
        return R.ok(orderLogRePayService.save(orderLogPay));
    }

    /**
     * 修改还款订单流水表
     * @param orderLogPay 支付订单流水表
     * @return R
     */
    @ApiOperation(value = "修改还款订单流水表", notes = "修改还款订单流水表")
    @SysLog("修改还款订单流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('order_orderlogrepay_edit')" )
    public R updateById(@RequestBody OrderLogPay orderLogPay) {
        return R.ok(orderLogRePayService.updateById(orderLogPay));
    }

    /**
     * 通过id删除还款订单流水表
     * @param orderId id
     * @return R
     */
    @ApiOperation(value = "通过id删除还款订单流水表", notes = "通过id删除还款订单流水表")
    @SysLog("通过id删除还款订单流水表" )
    @DeleteMapping("/{orderId}" )
    @PreAuthorize("@pms.hasPermission('order_orderlogrepay_del')" )
    public R removeById(@PathVariable String orderId) {
        return R.ok(orderLogRePayService.removeById(orderId));
    }


}
