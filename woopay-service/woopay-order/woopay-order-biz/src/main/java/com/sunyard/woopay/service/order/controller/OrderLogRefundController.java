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
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.order.dto.req.QueryOrderLogRefundReqDto;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 退款订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:53
 */
@RestController
@AllArgsConstructor
@RequestMapping("/orderlogrefund" )
@Api(value = "orderlogrefund", tags = "退款订单流水表管理")
public class OrderLogRefundController {

    private final  OrderLogRefundService orderLogRefundService;

    /**
     * 分页查询(平台)
     * @param page 分页对象
     * @param queryOrderLogRefundReqDto 退款订单流水表查询条件
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('order_orderlogrefund_view')" )
    public R getOrderLogRefundPage(Page page, QueryOrderLogRefundReqDto queryOrderLogRefundReqDto) {
        return R.ok(orderLogRefundService.queryOrderLogRefundPage(page, queryOrderLogRefundReqDto));
    }

	/**
	 * 分页查询(商户)
	 * @param page 分页对象
	 * @param queryOrderLogRefundReqDto 退款订单流水表查询条件
	 * @return
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@GetMapping("/pageM" )
	//@PreAuthorize("@pms.hasPermission('order_orderlogrefund_view')" )
	public R getOrderLogRefundPageM(Page page, QueryOrderLogRefundReqDto queryOrderLogRefundReqDto) {
		return R.ok(orderLogRefundService.queryOrderLogRefundPage(page, queryOrderLogRefundReqDto));
	}


    /**
     * 通过id查询退款订单流水表
     * @param orderId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{orderId}" )
    @PreAuthorize("@pms.hasPermission('order_orderlogrefund_view')" )
    public R getById(@PathVariable("orderId" ) String orderId) {
        return R.ok(orderLogRefundService.getById(orderId));
    }

    /**
     * 新增退款订单流水表
     * @param orderLogRefund 退款订单流水表
     * @return R
     */
    @ApiOperation(value = "新增退款订单流水表", notes = "新增退款订单流水表")
    @SysLog("新增退款订单流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('order_orderlogrefund_add')" )
    public R save(@RequestBody OrderLogRefund orderLogRefund) {
        return R.ok(orderLogRefundService.save(orderLogRefund));
    }

    /**
     * 修改退款订单流水表
     * @param orderLogRefund 退款订单流水表
     * @return R
     */
    @ApiOperation(value = "修改退款订单流水表", notes = "修改退款订单流水表")
    @SysLog("修改退款订单流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('order_orderlogrefund_edit')" )
    public R updateById(@RequestBody OrderLogRefund orderLogRefund) {
        return R.ok(orderLogRefundService.updateById(orderLogRefund));
    }

    /**
     * 通过id删除退款订单流水表
     * @param orderId id
     * @return R
     */
    @ApiOperation(value = "通过id删除退款订单流水表", notes = "通过id删除退款订单流水表")
    @SysLog("通过id删除退款订单流水表" )
    @DeleteMapping("/{orderId}" )
    @PreAuthorize("@pms.hasPermission('order_orderlogrefund_del')" )
    public R removeById(@PathVariable String orderId) {
        return R.ok(orderLogRefundService.removeById(orderId));
    }


}
