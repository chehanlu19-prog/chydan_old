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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.OrderLogSettle;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.service.order.service.OrderLogSettleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 结算日志表
 *
 * @author xin.zh
 * @date 2021-12-22 19:21:49
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/orderlogsettle")
@Api(value = "orderlogsettle", tags = "结算日志表管理")
public class OrderLogSettleController {

    private final OrderLogSettleService orderLogSettleService;

    /**
     * 分页查询
     *
     * @param page           分页对象
     * @param orderLogSettle 结算日志表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    @PreAuthorize("@pms.hasPermission('data_orderlogsettle_view')")
    public R getOrderLogSettlePage(Page page, OrderLogSettle orderLogSettle) {
        return R.ok(orderLogSettleService.page(page, Wrappers.query(orderLogSettle)));
    }


    /**
     * 通过id查询结算日志表
     *
     * @param logId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{logId}")
    @PreAuthorize("@pms.hasPermission('data_orderlogsettle_view')")
    public R getById(@PathVariable("logId") String logId) {
        return R.ok(orderLogSettleService.getById(logId));
    }

    /**
     * 新增结算日志表
     *
     * @param orderLogSettle 结算日志表
     * @return R
     */
    @ApiOperation(value = "新增结算日志表", notes = "新增结算日志表")
    @SysLog("新增结算日志表")
    @PostMapping
    @PreAuthorize("@pms.hasPermission('data_orderlogsettle_add')")
    public R save(@RequestBody OrderLogSettle orderLogSettle) {
        return R.ok(orderLogSettleService.save(orderLogSettle));
    }

    /**
     * 修改结算日志表
     *
     * @param orderLogSettle 结算日志表
     * @return R
     */
    @ApiOperation(value = "修改结算日志表", notes = "修改结算日志表")
    @SysLog("修改结算日志表")
    @PutMapping
    @PreAuthorize("@pms.hasPermission('data_orderlogsettle_edit')")
    public R updateById(@RequestBody OrderLogSettle orderLogSettle) {
        return R.ok(orderLogSettleService.updateById(orderLogSettle));
    }

    /**
     * 通过id删除结算日志表
     *
     * @param logId id
     * @return R
     */
    @ApiOperation(value = "通过id删除结算日志表", notes = "通过id删除结算日志表")
    @SysLog("通过id删除结算日志表")
    @DeleteMapping("/{logId}")
    @PreAuthorize("@pms.hasPermission('data_orderlogsettle_del')")
    public R removeById(@PathVariable String logId) {
        return R.ok(orderLogSettleService.removeById(logId));
    }


    /**
     * 导出excel 表格
     *
     * @param orderLogSettle 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('data_orderlogsettle_export')")
    public List<OrderLogSettle> export(OrderLogSettle orderLogSettle) {
        return orderLogSettleService.list(Wrappers.query(orderLogSettle));
    }

    @Inner(false)
    @RequestMapping(value = "/findOne")
    public R<OrderLogSettle> findOne(@RequestParam("organId") String organId, @RequestParam("billDate") String billDate) {
        OrderLogSettle orderLogSettle = orderLogSettleService.findOne(organId, billDate);
        return R.ok(orderLogSettle);
    }

    @Inner(false)
    @RequestMapping(value = "/calc/inAmt")
    R<CollectionPo> calcInAmt(@RequestParam("organId") String organId, @RequestParam("billDate") String billDate) {
        return R.ok(orderLogSettleService.calcInAmt(organId, billDate));
    }

    @Inner(value = false)
    @PostMapping(value = "/recordSettleLog")
    R<Boolean> recordSettleLog(@RequestBody OrderLogSettle orderLogSettle) {
        return R.ok(orderLogSettleService.save(orderLogSettle));
    }

    @Inner(value = false)
    @PostMapping(value = "/updateSettleLog")
    R<Boolean> updateSettleLog(@RequestBody OrderLogSettle orderLogSettle) {
        return R.ok(orderLogSettleService.updateById(orderLogSettle));
    }
}
