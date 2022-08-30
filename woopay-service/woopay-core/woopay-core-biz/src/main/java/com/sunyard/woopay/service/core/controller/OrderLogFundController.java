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

package com.sunyard.woopay.service.core.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kuye.chydan.service.order.dto.OrderLogFundDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 资金操作订单流水表
 *
 * @author pigx code order
 * @date 2021-12-16 17:33:04
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/orderlogfund")
@Api(value = "orderlogfund", tags = "资金操作订单流水表管理")
public class OrderLogFundController {

    private final OrderLogFundService orderLogFundService;

    /**
     * 分页查询
     *
     * @param page         分页对象
     * @param orderLogFund 资金操作订单流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    @PreAuthorize("@pms.hasPermission('data_orderlogfund_view')")
    public R getOrderLogFundPage(Page page, OrderLogFundDto orderLogFund) {
        return R.ok(orderLogFundService.pageInfo(page, orderLogFund));
    }

    /**
     * 分页查询
     *
     * @param page         分页对象
     * @param orderLogFund 资金操作订单流水表
     * @return
     */
    @ApiOperation(value = "商户分页查询", notes = "商户分页查询")
    @GetMapping("/mchnt/page")
    @PreAuthorize("@pms.hasPermission('mchnt_data_orderlogfund_view')")
    public R getOrderLogFundPageWithMchnt(Page page, OrderLogFundDto orderLogFund) {
        WoopayUser user = SecurityUtils.getUser();
        if (!StringUtils.equals(user.getOrganType(), "M")) {
            return R.failed("非法用户");
        }
        if(StringUtils.isEmpty(user.getOrganId())){
            return R.failed("非法用户");
        }
        orderLogFund.setBlngSrcTp(user.getOrganType());
        orderLogFund.setBlngSrcId(user.getOrganId());
        return R.ok(orderLogFundService.pageInfo(page, orderLogFund));
    }


    /**
     * 通过id查询资金操作订单流水表
     *
     * @param orderId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{orderId}")
    @PreAuthorize("@pms.hasPermission('data_orderlogfund_view')")
    public R getById(@PathVariable("orderId") String orderId) {
        return R.ok(orderLogFundService.getById(orderId));
    }

    /**
     * 新增资金操作订单流水表
     *
     * @param orderLogFund 资金操作订单流水表
     * @return R
     */
    @ApiOperation(value = "新增资金操作订单流水表", notes = "新增资金操作订单流水表")
    @SysLog("新增资金操作订单流水表")
    @PostMapping
    @PreAuthorize("@pms.hasPermission('data_orderlogfund_add')")
    public R save(@RequestBody OrderLogFund orderLogFund) {
        return R.ok(orderLogFundService.save(orderLogFund));
    }

    /**
     * 修改资金操作订单流水表
     *
     * @param orderLogFund 资金操作订单流水表
     * @return R
     */
    @ApiOperation(value = "修改资金操作订单流水表", notes = "修改资金操作订单流水表")
    @SysLog("修改资金操作订单流水表")
    @PutMapping
    @PreAuthorize("@pms.hasPermission('data_orderlogfund_edit')")
    public R updateById(@RequestBody OrderLogFund orderLogFund) {
        return R.ok(orderLogFundService.updateById(orderLogFund));
    }

    /**
     * 通过id删除资金操作订单流水表
     *
     * @param orderId id
     * @return R
     */
    @ApiOperation(value = "通过id删除资金操作订单流水表", notes = "通过id删除资金操作订单流水表")
    @SysLog("通过id删除资金操作订单流水表")
    @DeleteMapping("/{orderId}")
    @PreAuthorize("@pms.hasPermission('data_orderlogfund_del')")
    public R removeById(@PathVariable String orderId) {
        return R.ok(orderLogFundService.removeById(orderId));
    }


    /**
     * 导出excel 表格
     *
     * @param orderLogFund 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('data_orderlogfund_export')")
    public List<OrderLogFund> export(OrderLogFund orderLogFund) {
        return orderLogFundService.list(Wrappers.query(orderLogFund));
    }

    @Inner(value = false)
    @ApiOperation(value = "查询充值订单", notes = "查询充值订单")
    @RequestMapping(value = "/recharge/query")
    public R<OrderLogFund> queryRecharge(@RequestParam("outOrderId") String outOrderId) {
        return R.ok(orderLogFundService.queryRecharge(outOrderId));
    }

    @Inner(value = false)
    @ApiOperation(value = "记录充值订单", notes = "记录充值订单")
    @PostMapping(value = "/recharge/save")
    R<Boolean> saveOrderLogFund(@RequestBody OrderLogFund orderLogFund) {
        return R.ok(orderLogFundService.save(orderLogFund));
    }

    @Inner(value = false)
    @ApiOperation(value = "更新充值订单", notes = "更新充值订单")
    @PostMapping(value = "/recharge/update")
    R<Boolean> updateOrderLogFund(@RequestBody OrderLogFund orderLogFund) {
        orderLogFund.setUpdatedTime(LocalDateTime.now());
        return R.ok(orderLogFundService.updateById(orderLogFund));
    }

    @Inner(value = false)
    @ApiOperation(value = "查询提现订单", notes = "查询提现订单")
    @RequestMapping(value = "/withdraw/query")
    public R<OrderLogFund> queryWithdraw(@RequestParam("outOrderId") String outOrderId) {
        return R.ok(orderLogFundService.queryWithdraw(outOrderId));
    }

    @Inner(value = false)
    @ApiOperation(value = "记录提现订单", notes = "记录提现订单")
    @PostMapping(value = "/withdraw/save")
    R<Boolean> saveWithdraw(@RequestBody OrderLogFund orderLogFund) {
        orderLogFund.setCreatedTime(LocalDateTime.now());
        orderLogFund.setUpdatedTime(LocalDateTime.now());
        return R.ok(orderLogFundService.save(orderLogFund));
    }

    @Inner(value = false)
    @ApiOperation(value = "更新提现订单", notes = "更新提现订单")
    @PostMapping(value = "/withdraw/update")
    R<Boolean> updateWithdraw(@RequestBody OrderLogFund orderLogFund) {
        orderLogFund.setUpdatedTime(LocalDateTime.now());
        return R.ok(orderLogFundService.updateById(orderLogFund));
    }

	@Inner(value = false)
	@ApiOperation(value = "查询充值/提现订单", notes = "查询充值/提现订单")
	@RequestMapping(value = "/withdrawandrecharge/query")
	public R<OrderLogFund> queryWithdrawAndRecharge(@RequestParam("outOrderId") String outOrderId) {
		return R.ok(orderLogFundService.queryWithdrawandRecharge(outOrderId,null));
	}
}
