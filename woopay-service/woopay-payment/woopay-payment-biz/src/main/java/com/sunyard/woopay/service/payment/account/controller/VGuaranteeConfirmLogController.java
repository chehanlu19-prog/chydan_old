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
import com.sunyard.woopay.service.payment.account.entity.VGuaranteeConfirmLog;
import com.sunyard.woopay.service.payment.account.service.VGuaranteeConfirmLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 担保确认流水表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:05
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vguaranteeconfirmlog" )
@Api(value = "vguaranteeconfirmlog", tags = "担保确认流水表管理")
public class VGuaranteeConfirmLogController {

    private final VGuaranteeConfirmLogService vGuaranteeConfirmLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vGuaranteeConfirmLog 担保确认流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('guaranteeconfirmlog_view')" )
    public R getVGuaranteeConfirmLogPage(Page page, VGuaranteeConfirmLog vGuaranteeConfirmLog) {
        return R.ok(vGuaranteeConfirmLogService.page(page, Wrappers.query(vGuaranteeConfirmLog)));
    }


    /**
     * 通过id查询担保确认流水表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('vguaranteeconfirmlog_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(vGuaranteeConfirmLogService.getById(id));
    }

    /**
     * 新增担保确认流水表
     * @param vGuaranteeConfirmLog 担保确认流水表
     * @return R
     */
    @ApiOperation(value = "新增担保确认流水表", notes = "新增担保确认流水表")
    @SysLog("新增担保确认流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('vguaranteeconfirmlog_add')" )
    public R save(@RequestBody VGuaranteeConfirmLog vGuaranteeConfirmLog) {
        return R.ok(vGuaranteeConfirmLogService.save(vGuaranteeConfirmLog));
    }

    /**
     * 修改担保确认流水表
     * @param vGuaranteeConfirmLog 担保确认流水表
     * @return R
     */
    @ApiOperation(value = "修改担保确认流水表", notes = "修改担保确认流水表")
    @SysLog("修改担保确认流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('vguaranteeconfirmlog_edit')" )
    public R updateById(@RequestBody VGuaranteeConfirmLog vGuaranteeConfirmLog) {
        return R.ok(vGuaranteeConfirmLogService.updateById(vGuaranteeConfirmLog));
    }

    /**
     * 通过id删除担保确认流水表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除担保确认流水表", notes = "通过id删除担保确认流水表")
    @SysLog("通过id删除担保确认流水表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('vguaranteeconfirmlog_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(vGuaranteeConfirmLogService.removeById(id));
    }

    /**
     * 分页查询
     * @param page 分页对象
     * @param vGuaranteeConfirmLog 担保确认流水表
     * @return
     */
    @GetMapping("/report" )
    public R getVGuaranteeConfirmLogReport(Page page, VGuaranteeConfirmLog vGuaranteeConfirmLog) {
        return R.ok(vGuaranteeConfirmLogService.reportPage(page, vGuaranteeConfirmLog));
    }

}
