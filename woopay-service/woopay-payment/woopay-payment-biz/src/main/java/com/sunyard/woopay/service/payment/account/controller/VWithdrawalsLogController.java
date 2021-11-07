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
import com.pig4cloud.plugin.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.account.entity.VWithdrawalsLog;
import com.sunyard.woopay.service.payment.account.service.VWithdrawalsLogService;
import com.sunyard.woopay.service.payment.dto.VWithdrawalsLogDto;
import com.sunyard.woopay.service.payment.dto.VWithdrawalsLogEntity;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 提现流水表
 *
 * @author pigx code generator
 * @date 2021-04-01 16:55:31
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vwithdrawalslog" )
@Api(value = "vwithdrawalslog", tags = "提现流水表管理")
public class VWithdrawalsLogController {

    private final VWithdrawalsLogService vWithdrawalsLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vWithdrawalsLogDto 提现流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('account_vwithdrawalslog_view')" )
    public R getVWithdrawalsLogPage(Page page, VWithdrawalsLogDto vWithdrawalsLogDto) {
        return R.ok(vWithdrawalsLogService.pageList(page, vWithdrawalsLogDto));
    }


    /**
     * 通过id查询提现流水表
     * @param withdrawalsId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{withdrawalsId}" )
    @PreAuthorize("@pms.hasPermission('account_vwithdrawalslog_view')" )
    public R getById(@PathVariable("withdrawalsId" ) String withdrawalsId) {
        return R.ok(vWithdrawalsLogService.getById(withdrawalsId));
    }

    /**
     * 新增提现流水表
     * @param vWithdrawalsLog 提现流水表
     * @return R
     */
    @ApiOperation(value = "新增提现流水表", notes = "新增提现流水表")
    @SysLog("新增提现流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('account_vwithdrawalslog_add')" )
    public R save(@RequestBody VWithdrawalsLog vWithdrawalsLog) {
        return R.ok(vWithdrawalsLogService.save(vWithdrawalsLog));
    }

    /**
     * 修改提现流水表
     * @param vWithdrawalsLog 提现流水表
     * @return R
     */
    @ApiOperation(value = "修改提现流水表", notes = "修改提现流水表")
    @SysLog("修改提现流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('account_vwithdrawalslog_edit')" )
    public R updateById(@RequestBody VWithdrawalsLog vWithdrawalsLog) {
        return R.ok(vWithdrawalsLogService.updateById(vWithdrawalsLog));
    }

    /**
     * 通过id删除提现流水表
     * @param withdrawalsId id
     * @return R
     */
    @ApiOperation(value = "通过id删除提现流水表", notes = "通过id删除提现流水表")
    @SysLog("通过id删除提现流水表" )
    @DeleteMapping("/{withdrawalsId}" )
    @PreAuthorize("@pms.hasPermission('account_vwithdrawalslog_del')" )
    public R removeById(@PathVariable String withdrawalsId) {
        return R.ok(vWithdrawalsLogService.deleteBywithdrawalId(withdrawalsId));
    }


    /**
     * 通过id删除提现流水表
     * @param   vWithdrawalsLogDto
     * @return R
     */
    @ApiOperation(value = "导出提现流水", notes = "导出提现流水")
    @ResponseExcel(name = "提现流水")
    @GetMapping("/excelReport" )
    public List<VWithdrawalsLogEntity> excel(VWithdrawalsLogDto vWithdrawalsLogDto) {
        List<VWithdrawalsLogEntity> list=vWithdrawalsLogService.excelList(vWithdrawalsLogDto);
        return list;
    }


}
