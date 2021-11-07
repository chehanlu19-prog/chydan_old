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
import com.sunyard.woopay.service.account.entity.WithdrawalsReport;
import com.sunyard.woopay.service.account.manager.WithdrawalManage;
import com.sunyard.woopay.service.account.service.WithdrawalsReportService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 二级商户提现统计
 *
 * @author wd
 * @date 2021-05-25 10:57:10
 */
@RestController
@AllArgsConstructor
@RequestMapping("/withdrawalsreport" )
@Api(value = "withdrawalsreport", tags = "二级商户提现统计管理")
public class WithdrawalsReportController {

    private final  WithdrawalsReportService withdrawalsReportService;

    @Autowired
    private WithdrawalManage withdrawalManage;

    /**
     * 分页查询
     * @param page 分页对象
     * @param withdrawalsReport 二级商户提现统计
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('service.virtual.account_withdrawalsreport_view')" )
    public R getWithdrawalsReportPage(Page page, WithdrawalsReport withdrawalsReport) {
        return R.ok(withdrawalsReportService.page(page, Wrappers.query(withdrawalsReport)));
    }


    /**
     * 通过id查询二级商户提现统计
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('service.virtual.account_withdrawalsreport_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(withdrawalsReportService.getById(id));
    }

    /**
     * 新增二级商户提现统计
     * @param withdrawalsReport 二级商户提现统计
     * @return R
     */
    @ApiOperation(value = "新增二级商户提现统计", notes = "新增二级商户提现统计")
    @SysLog("新增二级商户提现统计" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('service.virtual.account_withdrawalsreport_add')" )
    public R save(@RequestBody WithdrawalsReport withdrawalsReport) {
        return R.ok(withdrawalsReportService.save(withdrawalsReport));
    }

    /**
     * 修改二级商户提现统计
     * @param withdrawalsReport 二级商户提现统计
     * @return R
     */
    @ApiOperation(value = "修改二级商户提现统计", notes = "修改二级商户提现统计")
    @SysLog("修改二级商户提现统计" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('service.virtual.account_withdrawalsreport_edit')" )
    public R updateById(@RequestBody WithdrawalsReport withdrawalsReport) {
        return R.ok(withdrawalsReportService.updateById(withdrawalsReport));
    }

    /**
     * 通过id删除二级商户提现统计
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除二级商户提现统计", notes = "通过id删除二级商户提现统计")
    @SysLog("通过id删除二级商户提现统计" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('service.virtual.account_withdrawalsreport_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(withdrawalsReportService.removeById(id));
    }

	/**
	 * 二级商户提现统计
	 * @param date
	 * @return
	 */
	@Inner(false)
	@PostMapping("/tatistic")
	ResponseDto withdrawalStatistic(@RequestParam(value = "date") String date){
		return ResponseDto.successResp(withdrawalManage.withdrawalStatistic(date));
	}



}
