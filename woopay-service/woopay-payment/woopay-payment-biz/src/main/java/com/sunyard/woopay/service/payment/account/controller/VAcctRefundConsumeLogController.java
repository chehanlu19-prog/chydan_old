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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.account.entity.VAcctRefundConsumeLog;
import com.sunyard.woopay.service.payment.account.service.VAcctRefundConsumeLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 虚拟账退款流水表
 *
 * @author daoq.c
 * @date 2021-04-11 11:28:19
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vacctrefundconsumelog" )
@Api(value = "vacctrefundconsumelog", tags = "虚拟账退款流水表管理")
public class VAcctRefundConsumeLogController {

    private final VAcctRefundConsumeLogService vAcctRefundConsumeLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vAcctRefundConsumeLog 虚拟账退款流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
//    @PreAuthorize("@pms.hasPermission('generator_vacctrefundconsumelog_view')" )
    public R getVAcctRefundConsumeLogPage(Page page, VAcctRefundConsumeLog vAcctRefundConsumeLog) {
        return R.ok(vAcctRefundConsumeLogService.page(page, Wrappers.query(vAcctRefundConsumeLog)));
    }


    /**
     * 通过id查询虚拟账退款流水表
     * @param refundConsumeId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{refundConsumeId}" )
    @PreAuthorize("@pms.hasPermission('generator_vacctrefundconsumelog_view')" )
    public R getById(@PathVariable("refundConsumeId" ) String refundConsumeId) {
        return R.ok(vAcctRefundConsumeLogService.getById(refundConsumeId));
    }

    /**
     * 新增虚拟账退款流水表
     * @param vAcctRefundConsumeLog 虚拟账退款流水表
     * @return R
     */
    @ApiOperation(value = "新增虚拟账退款流水表", notes = "新增虚拟账退款流水表")
    @SysLog("新增虚拟账退款流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_vacctrefundconsumelog_add')" )
    public R save(@RequestBody VAcctRefundConsumeLog vAcctRefundConsumeLog) {
        return R.ok(vAcctRefundConsumeLogService.save(vAcctRefundConsumeLog));
    }

    /**
     * 修改虚拟账退款流水表
     * @param vAcctRefundConsumeLog 虚拟账退款流水表
     * @return R
     */
    @ApiOperation(value = "修改虚拟账退款流水表", notes = "修改虚拟账退款流水表")
    @SysLog("修改虚拟账退款流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_vacctrefundconsumelog_edit')" )
    public R updateById(@RequestBody VAcctRefundConsumeLog vAcctRefundConsumeLog) {
        return R.ok(vAcctRefundConsumeLogService.updateById(vAcctRefundConsumeLog));
    }

    /**
     * 通过id删除虚拟账退款流水表
     * @param refundConsumeId id
     * @return R
     */
    @ApiOperation(value = "通过id删除虚拟账退款流水表", notes = "通过id删除虚拟账退款流水表")
    @SysLog("通过id删除虚拟账退款流水表" )
    @DeleteMapping("/{refundConsumeId}" )
    @PreAuthorize("@pms.hasPermission('generator_vacctrefundconsumelog_del')" )
    public R removeById(@PathVariable String refundConsumeId) {
        return R.ok(vAcctRefundConsumeLogService.removeById(refundConsumeId));
    }

}
