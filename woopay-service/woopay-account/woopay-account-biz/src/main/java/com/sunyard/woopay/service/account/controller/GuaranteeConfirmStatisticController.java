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

package com.sunyard.woopay.service.account.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.entity.GuaranteeConfirmStatistic;
import com.sunyard.woopay.service.account.manager.WithdrawalManage;
import com.sunyard.woopay.service.account.service.GuaranteeConfirmStatisticService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 担保结算统计
 *
 * @author pigx code generator
 * @date 2021-07-13 17:07:47
 */
@RestController
@AllArgsConstructor
@RequestMapping("/guaranteeconfirmstatistic" )
@Api(value = "guaranteeconfirmstatistic", tags = "担保结算统计管理")
public class GuaranteeConfirmStatisticController {

    private final GuaranteeConfirmStatisticService guaranteeConfirmStatisticService;

    @Autowired
    private WithdrawalManage withdrawalManage;

    /**
     * 分页查询
     * @param page 分页对象
     * @param guaranteeConfirmStatistic 担保结算统计
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('account_guaranteeconfirmstatistic_view')" )
    public R getGuaranteeConfirmStatisticPage(Page page, GuaranteeConfirmStatistic guaranteeConfirmStatistic) {
        return R.ok(guaranteeConfirmStatisticService.page(page, Wrappers.query(guaranteeConfirmStatistic)));
    }


    /**
     * 通过id查询担保结算统计
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('account_guaranteeconfirmstatistic_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(guaranteeConfirmStatisticService.getById(id));
    }

    /**
     * 新增担保结算统计
     * @param guaranteeConfirmStatistic 担保结算统计
     * @return R
     */
    @ApiOperation(value = "新增担保结算统计", notes = "新增担保结算统计")
    @SysLog("新增担保结算统计" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('account_guaranteeconfirmstatistic_add')" )
    public R save(@RequestBody GuaranteeConfirmStatistic guaranteeConfirmStatistic) {
        return R.ok(guaranteeConfirmStatisticService.save(guaranteeConfirmStatistic));
    }

    /**
     * 修改担保结算统计
     * @param guaranteeConfirmStatistic 担保结算统计
     * @return R
     */
    @ApiOperation(value = "修改担保结算统计", notes = "修改担保结算统计")
    @SysLog("修改担保结算统计" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('account_guaranteeconfirmstatistic_edit')" )
    public R updateById(@RequestBody GuaranteeConfirmStatistic guaranteeConfirmStatistic) {
        return R.ok(guaranteeConfirmStatisticService.updateById(guaranteeConfirmStatistic));
    }

    /**
     * 通过id删除担保结算统计
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除担保结算统计", notes = "通过id删除担保结算统计")
    @SysLog("通过id删除担保结算统计" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('account_guaranteeconfirmstatistic_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(guaranteeConfirmStatisticService.removeById(id));
    }

    /**
     * 根据日期统计交易报表
     * @param lastDay
     * @return
     */
    @Inner(value = false)
    @RequestMapping("/confirmStatictics")
    ResponseDto dealConfirmStatistics(@RequestParam("lastDay") String lastDay) {
        return ResponseDto.successResp(withdrawalManage.dealConfirmStatistics(lastDay));
    }


}
