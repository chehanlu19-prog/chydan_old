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
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.account.entity.VAcctWithdrawalsLog;
import com.sunyard.woopay.service.account.service.VAcctWithdrawalsLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 提现流水表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:05
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vwithdrawalslog" )
@Api(value = "vwithdrawalslog", tags = "提现流水表管理")
public class VWithdrawalsLogController {

    private final VAcctWithdrawalsLogService vAcctWithdrawalsLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vAcctWithdrawalsLog 提现流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_vwithdrawalslog_view')" )
    public R getVWithdrawalsLogPage(Page page, VAcctWithdrawalsLog vAcctWithdrawalsLog) {
        return R.ok(vAcctWithdrawalsLogService.page(page, Wrappers.query(vAcctWithdrawalsLog)));
    }


    /**
     * 通过id查询提现流水表
     * @param withdrawalsId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{withdrawalsId}" )
    @PreAuthorize("@pms.hasPermission('generator_vwithdrawalslog_view')" )
    public R getById(@PathVariable("withdrawalsId" ) String withdrawalsId) {
        return R.ok(vAcctWithdrawalsLogService.getById(withdrawalsId));
    }

    /**
     * 新增提现流水表
     * @param vAcctWithdrawalsLog 提现流水表
     * @return R
     */
    @ApiOperation(value = "新增提现流水表", notes = "新增提现流水表")
    @SysLog("新增提现流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_vwithdrawalslog_add')" )
    public R save(@RequestBody VAcctWithdrawalsLog vAcctWithdrawalsLog) {
        return R.ok(vAcctWithdrawalsLogService.save(vAcctWithdrawalsLog));
    }

    /**
     * 修改提现流水表
     * @param vAcctWithdrawalsLog 提现流水表
     * @return R
     */
    @ApiOperation(value = "修改提现流水表", notes = "修改提现流水表")
    @SysLog("修改提现流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_vwithdrawalslog_edit')" )
    public R updateById(@RequestBody VAcctWithdrawalsLog vAcctWithdrawalsLog) {
        return R.ok(vAcctWithdrawalsLogService.updateById(vAcctWithdrawalsLog));
    }

    /**
     * 通过id删除提现流水表
     * @param withdrawalsId id
     * @return R
     */
    @ApiOperation(value = "通过id删除提现流水表", notes = "通过id删除提现流水表")
    @SysLog("通过id删除提现流水表" )
    @DeleteMapping("/{withdrawalsId}" )
    @PreAuthorize("@pms.hasPermission('generator_vwithdrawalslog_del')" )
    public R removeById(@PathVariable String withdrawalsId) {
        return R.ok(vAcctWithdrawalsLogService.removeById(withdrawalsId));
    }

}
