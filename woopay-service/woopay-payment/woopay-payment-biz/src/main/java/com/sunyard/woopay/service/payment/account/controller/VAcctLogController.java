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
import com.sunyard.woopay.service.payment.account.entity.VAcctLog;
import com.sunyard.woopay.service.payment.account.service.VAcctLogService;
import com.sunyard.woopay.service.payment.dto.VAcctLogDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 虚拟账务流水主表
 *
 * @author daoq.c
 * @date 2021-03-29 20:41:04
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vacctlog" )
@Api(value = "vacctlog", tags = "虚拟账务流水主表管理")
public class VAcctLogController {

    private final VAcctLogService vAcctLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vAcctLogDto 虚拟账务流水主表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_vacctlog_view')" )
    public R getVAcctLogPage(Page page, VAcctLogDto vAcctLogDto) {
        return R.ok(vAcctLogService.pageList(page, vAcctLogDto));
    }


    /**
     * 通过id查询虚拟账务流水主表
     * @param acctId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{acctId}" )
    @PreAuthorize("@pms.hasPermission('generator_vacctlog_view')" )
    public R getById(@PathVariable("acctId" ) String acctId) {
        return R.ok(vAcctLogService.getById(acctId));
    }

    /**
     * 新增虚拟账务流水主表
     * @param vAcctLog 虚拟账务流水主表
     * @return R
     */
    @ApiOperation(value = "新增虚拟账务流水主表", notes = "新增虚拟账务流水主表")
    @SysLog("新增虚拟账务流水主表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_vacctlog_add')" )
    public R save(@RequestBody VAcctLog vAcctLog) {
        return R.ok(vAcctLogService.save(vAcctLog));
    }

    /**
     * 修改虚拟账务流水主表
     * @param vAcctLog 虚拟账务流水主表
     * @return R
     */
    @ApiOperation(value = "修改虚拟账务流水主表", notes = "修改虚拟账务流水主表")
    @SysLog("修改虚拟账务流水主表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_vacctlog_edit')" )
    public R updateById(@RequestBody VAcctLog vAcctLog) {
        return R.ok(vAcctLogService.updateById(vAcctLog));
    }

    /**
     * 通过id删除虚拟账务流水主表
     * @param acctId id
     * @return R
     */
    @ApiOperation(value = "通过id删除虚拟账务流水主表", notes = "通过id删除虚拟账务流水主表")
    @SysLog("通过id删除虚拟账务流水主表" )
    @DeleteMapping("/{acctId}" )
    @PreAuthorize("@pms.hasPermission('generator_vacctlog_del')" )
    public R removeById(@PathVariable String acctId) {
        return R.ok(vAcctLogService.removeById(acctId));
    }

}
