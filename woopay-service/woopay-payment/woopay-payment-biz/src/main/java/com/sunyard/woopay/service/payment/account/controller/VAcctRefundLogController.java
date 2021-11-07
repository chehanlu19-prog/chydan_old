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
import com.sunyard.woopay.service.payment.account.entity.VAcctRefundLog;
import com.sunyard.woopay.service.payment.account.service.VAcctRefundLogService;
import com.sunyard.woopay.service.payment.dto.VAcctRefundLogDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 虚拟账退款流水表
 *
 * @author daoq.c
 * @date 2021-04-11 11:28:18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vacctrefundlog" )
@Api(value = "vacctrefundlog", tags = "虚拟账退款流水表管理")
public class VAcctRefundLogController {

    private final VAcctRefundLogService vAcctRefundLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vAcctRefundLogDto 虚拟账退款流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
//    @PreAuthorize("@pms.hasPermission('generator_vacctrefundlog_view')" )
    public R getVAcctRefundLogPage(Page page, VAcctRefundLogDto vAcctRefundLogDto) {
        return R.ok(vAcctRefundLogService.pageList(page, vAcctRefundLogDto));
    }


    /**
     * 通过id查询虚拟账退款流水表
     * @param refundId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{refundId}" )
    @PreAuthorize("@pms.hasPermission('generator_vacctrefundlog_view')" )
    public R getById(@PathVariable("refundId" ) String refundId) {
        return R.ok(vAcctRefundLogService.getById(refundId));
    }

    /**
     * 新增虚拟账退款流水表
     * @param vAcctRefundLog 虚拟账退款流水表
     * @return R
     */
    @ApiOperation(value = "新增虚拟账退款流水表", notes = "新增虚拟账退款流水表")
    @SysLog("新增虚拟账退款流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_vacctrefundlog_add')" )
    public R save(@RequestBody VAcctRefundLog vAcctRefundLog) {
        return R.ok(vAcctRefundLogService.save(vAcctRefundLog));
    }

    /**
     * 修改虚拟账退款流水表
     * @param vAcctRefundLog 虚拟账退款流水表
     * @return R
     */
    @ApiOperation(value = "修改虚拟账退款流水表", notes = "修改虚拟账退款流水表")
    @SysLog("修改虚拟账退款流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_vacctrefundlog_edit')" )
    public R updateById(@RequestBody VAcctRefundLog vAcctRefundLog) {
        return R.ok(vAcctRefundLogService.updateById(vAcctRefundLog));
    }

    /**
     * 通过id删除虚拟账退款流水表
     * @param refundId id
     * @return R
     */
    @ApiOperation(value = "通过id删除虚拟账退款流水表", notes = "通过id删除虚拟账退款流水表")
    @SysLog("通过id删除虚拟账退款流水表" )
    @DeleteMapping("/{refundId}" )
    @PreAuthorize("@pms.hasPermission('generator_vacctrefundlog_del')" )
    public R removeById(@PathVariable String refundId) {
        return R.ok(vAcctRefundLogService.removeById(refundId));
    }

}
