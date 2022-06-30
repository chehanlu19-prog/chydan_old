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

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.dto.req.DepositLoanCancelReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.QueryOrderLogPayReqDto;
import com.sunyard.woopay.service.order.dto.req.order.OrderLinkCustomerReqDto;
import com.sunyard.woopay.service.order.manager.PayOrderManager;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 支付订单流水表
 *
 * @author pigx code order
 * @date 2021-11-19 17:12:56
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/orderlogpay" )
@Api(value = "orderlogpay", tags = "支付订单流水表管理")
public class OrderLogPayController {

    private final  OrderLogPayService orderLogPayService;

    /**
     * 分页查询(平台)
     * @param page 分页对象
     * @param queryOrderLogPayReqDto 支付订单流水表查询条件
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('order_orderlogpay_view')" )
    public R getOrderLogPayPage(Page page, QueryOrderLogPayReqDto queryOrderLogPayReqDto) {
        return R.ok(orderLogPayService.queryOrderLogPayPage(page,queryOrderLogPayReqDto));
    }

	/**
	 * 分页查询(商户)
	 * @param page 分页对象
	 * @param queryOrderLogPayReqDto 支付订单流水表查询条件
	 * @return
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@GetMapping("/pageM" )
	@PreAuthorize("@pms.hasPermission('order_orderlogpayM_view')" )
	public R getOrderLogPayPageM(Page page, QueryOrderLogPayReqDto queryOrderLogPayReqDto) {
		return orderLogPayService.queryOrderLogPayPageM(page,queryOrderLogPayReqDto);
	}


    /**
     * 通过id查询支付订单流水表
     * @param orderId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{orderId}" )
    @PreAuthorize("@pms.hasPermission('order_orderlogpay_view')" )
    public R getById(@PathVariable("orderId" ) String orderId) {
        return R.ok(orderLogPayService.getById(orderId));
    }

    /**
     * 新增支付订单流水表
     * @param orderLogPay 支付订单流水表
     * @return R
     */
    @ApiOperation(value = "新增支付订单流水表", notes = "新增支付订单流水表")
    @SysLog("新增支付订单流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('order_orderlogpay_add')" )
    public R save(@RequestBody OrderLogPay orderLogPay) {
        return R.ok(orderLogPayService.save(orderLogPay));
    }

    /**
     * 修改支付订单流水表
     * @param orderLogPay 支付订单流水表
     * @return R
     */
    @ApiOperation(value = "修改支付订单流水表", notes = "修改支付订单流水表")
    @SysLog("修改支付订单流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('order_orderlogpay_edit')" )
    public R updateById(@RequestBody OrderLogPay orderLogPay) {
        return R.ok(orderLogPayService.updateById(orderLogPay));
    }

    /**
     * 通过id删除支付订单流水表
     * @param orderId id
     * @return R
     */
    @ApiOperation(value = "通过id删除支付订单流水表", notes = "通过id删除支付订单流水表")
    @SysLog("通过id删除支付订单流水表" )
    @DeleteMapping("/{orderId}" )
    @PreAuthorize("@pms.hasPermission('order_orderlogpay_del')" )
    public R removeById(@PathVariable String orderId) {
        return R.ok(orderLogPayService.removeById(orderId));
    }

	/**
	 * 资方通知收买撤销
	 * 根据order_id修改deposit_loan_status
	 * @return
	 */
	@Inner(value = false)
	@PostMapping("/update/deposit/loan/status")
    public R updateDepositStatusById(@RequestBody DepositLoanCancelReqDto dto){
		log.info("根据orderId:{}修改订单表的deposit_loan_status",dto.getOrderId());
		return orderLogPayService.updateDepositStatusById(dto.getOrderId(),dto.getDepositLoanCancel());
	}


	/**
	 * 根据订单号,外部订单查询订单信息
	 * @param
	 * @return
	 */
	@Inner(value = false)
	@PostMapping("/query/order/totalAmt")
	public R<OrderLogPay> queryTotalAmtById(@RequestBody PayOrderQueryReqDto dto){
		log.info("根据订单号{}查询订单信息",dto.getOrderId());
		OrderLogPay orderLogPay = orderLogPayService.queryByOrderId(dto.getOrderId(), null);
		if (orderLogPay != null){
			return R.ok(orderLogPay);
		}
		return R.failed();
	}

    @ApiOperation(value = "商户账户管理-交易退款累计", notes = "商户账户管理-交易退款累计")
    @GetMapping("/queryPendFund" )
    public Rresult queryPendFund(OrderLogPay OrderLogPay) {
        return orderLogPayService.queryPendFund(OrderLogPay);
    }

    @Autowired
    private PayOrderManager payOrderManager;

	/**
	 * 订单设置用户信息
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "订单设置用户信息", notes = "订单设置用户信息")
	@PostMapping( value = "/setCusotmer" )
	@ParamVerify
	public R customerOrder(@RequestBody OrderLinkCustomerReqDto req) {
		log.info("支付订单设置用户请求参数:{}", JSON.toJSON(req));
		return payOrderManager.setCusotmer(req);
	}
}
