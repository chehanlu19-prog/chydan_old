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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.account.entity.VAcctConsumeLog;
import com.sunyard.woopay.service.payment.account.service.VAcctConsumeLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 虚拟账务消费流水表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:05
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vacctconsumelog" )
@Api(value = "vacctconsumelog", tags = "虚拟账务消费流水表管理")
public class VAcctConsumeLogController {

    private final VAcctConsumeLogService vAcctConsumeLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vAcctConsumeLog 虚拟账务消费流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
//    @PreAuthorize("@pms.hasPermission('generator_vacctconsumelog_view')" )
    public R getVAcctConsumeLogPage(Page page, VAcctConsumeLog vAcctConsumeLog) {
        return R.ok(vAcctConsumeLogService.page(page, Wrappers.query(vAcctConsumeLog)));
    }


    /**
     * 通过id查询虚拟账务消费流水表
     * @param acctConsumeId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{acctConsumeId}" )
    @PreAuthorize("@pms.hasPermission('generator_vacctconsumelog_view')" )
    public R getById(@PathVariable("acctConsumeId" ) String acctConsumeId) {
        return R.ok(vAcctConsumeLogService.getById(acctConsumeId));
    }

    /**
     * 新增虚拟账务消费流水表
     * @param vAcctConsumeLog 虚拟账务消费流水表
     * @return R
     */
    @ApiOperation(value = "新增虚拟账务消费流水表", notes = "新增虚拟账务消费流水表")
    @SysLog("新增虚拟账务消费流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_vacctconsumelog_add')" )
    public R save(@RequestBody VAcctConsumeLog vAcctConsumeLog) {
        return R.ok(vAcctConsumeLogService.save(vAcctConsumeLog));
    }

    /**
     * 修改虚拟账务消费流水表
     * @param vAcctConsumeLog 虚拟账务消费流水表
     * @return R
     */
    @ApiOperation(value = "修改虚拟账务消费流水表", notes = "修改虚拟账务消费流水表")
    @SysLog("修改虚拟账务消费流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_vacctconsumelog_edit')" )
    public R updateById(@RequestBody VAcctConsumeLog vAcctConsumeLog) {
        return R.ok(vAcctConsumeLogService.updateById(vAcctConsumeLog));
    }

    /**
     * 通过id删除虚拟账务消费流水表
     * @param acctConsumeId id
     * @return R
     */
    @ApiOperation(value = "通过id删除虚拟账务消费流水表", notes = "通过id删除虚拟账务消费流水表")
    @SysLog("通过id删除虚拟账务消费流水表" )
    @DeleteMapping("/{acctConsumeId}" )
    @PreAuthorize("@pms.hasPermission('generator_vacctconsumelog_del')" )
    public R removeById(@PathVariable String acctConsumeId) {
        return R.ok(vAcctConsumeLogService.removeById(acctConsumeId));
    }

    /**
     * 分页查询
     * @param page 分页对象
     * @param vAcctConsumeLog 虚拟账务消费流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/pageList" )
//    @PreAuthorize("@pms.hasPermission('generator_vacctconsumelog_view')" )
    public R listVAcctConsumeLogPage(Page page, VAcctConsumeLog vAcctConsumeLog) {
        QueryWrapper queryWrapper=new QueryWrapper();
        queryWrapper.eq("acct_id",vAcctConsumeLog.getAcctId());
        return R.ok(vAcctConsumeLogService.page(page,queryWrapper));
    }

}
