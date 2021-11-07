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
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.order.dto.TradeStatisticsDto;
import com.sunyard.woopay.service.order.manager.OrderManager;
import com.sunyard.woopay.service.order.po.TradeStatistics;
import com.sunyard.woopay.service.order.service.TradeStatisticsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 交易统计
 *
 * @author wd
 * @date 2021-05-18 10:20:42
 */
@RestController
@AllArgsConstructor
@RequestMapping("/tradestatistics" )
@Api(value = "tradestatistics", tags = "交易统计管理")
public class TradeStatisticsController {

    private final TradeStatisticsService tradeStatisticsService;

	@Autowired
	private OrderManager ordLogManager;

    /**
     * 分页查询
     * @param page 分页对象
     * @param tradeStatisticsDto 交易统计
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('order_tradestatistics_view')" )
    public R getTradeStatisticsPage(Page page, TradeStatisticsDto tradeStatisticsDto) {
        return R.ok(tradeStatisticsService.pageList(page,tradeStatisticsDto));
    }


    /**
     * 通过id查询交易统计
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('order_tradestatistics_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(tradeStatisticsService.getById(id));
    }

    /**
     * 新增交易统计
     * @param tradeStatistics 交易统计
     * @return R
     */
    @ApiOperation(value = "新增交易统计", notes = "新增交易统计")
    @SysLog("新增交易统计" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('order_tradestatistics_add')" )
    public R save(@RequestBody TradeStatistics tradeStatistics) {
        return R.ok(tradeStatisticsService.save(tradeStatistics));
    }

    /**
     * 修改交易统计
     * @param tradeStatistics 交易统计
     * @return R
     */
    @ApiOperation(value = "修改交易统计", notes = "修改交易统计")
    @SysLog("修改交易统计" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('order_tradestatistics_edit')" )
    public R updateById(@RequestBody TradeStatistics tradeStatistics) {
        return R.ok(tradeStatisticsService.updateById(tradeStatistics));
    }

    /**
     * 通过id删除交易统计
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除交易统计", notes = "通过id删除交易统计")
    @SysLog("通过id删除交易统计" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('order_tradestatistics_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(tradeStatisticsService.removeById(id));
    }

	/**
	 * 根据日期统计交易报表
	 * @param lastDay
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/createReport.do")
	ResponseDto dealTradeStatistics(@RequestParam("lastDay") String lastDay) {
		return ResponseDto.successResp(ordLogManager.dealTradeStatistics(lastDay));
	}

}
