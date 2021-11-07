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

package com.sunyard.woopay.service.payment.account.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.account.entity.WithdrawalsReport;
import com.sunyard.woopay.service.payment.account.service.WithdrawalsReportService;
import com.sunyard.woopay.service.payment.dto.WithdrawalsReportDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 提现交易统计
 *
 * @author pigx code generator
 * @date 2021-06-01 15:01:23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/withdrawalsreport" )
@Api(value = "withdrawalsreport", tags = "提现交易统计管理")
public class WithdrawalsReportController {

    private final WithdrawalsReportService withdrawalsReportService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param withdrawalsReportDto 提现交易统计
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('account_withdrawalsreport_view')" )
    public R getWithdrawalsReportPage(Page page, WithdrawalsReportDto withdrawalsReportDto) {
        return R.ok(withdrawalsReportService.pageList(page,withdrawalsReportDto));
    }


    /**
     * 通过id查询提现交易统计
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('account_withdrawalsreport_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(withdrawalsReportService.getById(id));
    }

    /**
     * 新增提现交易统计
     * @param withdrawalsReport 提现交易统计
     * @return R
     */
    @ApiOperation(value = "新增提现交易统计", notes = "新增提现交易统计")
    @SysLog("新增提现交易统计" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('account_withdrawalsreport_add')" )
    public R save(@RequestBody WithdrawalsReport withdrawalsReport) {
        return R.ok(withdrawalsReportService.save(withdrawalsReport));
    }

    /**
     * 修改提现交易统计
     * @param withdrawalsReport 提现交易统计
     * @return R
     */
    @ApiOperation(value = "修改提现交易统计", notes = "修改提现交易统计")
    @SysLog("修改提现交易统计" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('account_withdrawalsreport_edit')" )
    public R updateById(@RequestBody WithdrawalsReport withdrawalsReport) {
        return R.ok(withdrawalsReportService.updateById(withdrawalsReport));
    }

    /**
     * 通过id删除提现交易统计
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除提现交易统计", notes = "通过id删除提现交易统计")
    @SysLog("通过id删除提现交易统计" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('account_withdrawalsreport_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(withdrawalsReportService.removeById(id));
    }

}
