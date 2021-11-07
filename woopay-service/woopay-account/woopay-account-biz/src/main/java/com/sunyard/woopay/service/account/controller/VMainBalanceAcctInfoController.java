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
import com.sunyard.woopay.service.account.entity.VMainBalanceAcctInfo;
import com.sunyard.woopay.service.account.service.VMainBalanceAcctInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 电子账簿信息表
 *
 * @author daoq.c
 * @date 2021-04-09 16:08:25
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vmainbalanceacctinfo" )
@Api(value = "vmainbalanceacctinfo", tags = "电子账簿信息表管理")
public class VMainBalanceAcctInfoController {

    private final VMainBalanceAcctInfoService vMainBalanceAcctInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vMainBalanceAcctInfo 电子账簿信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_vmainbalanceacctinfo_view')" )
    public R getVMainBalanceAcctInfoPage(Page page, VMainBalanceAcctInfo vMainBalanceAcctInfo) {
        return R.ok(vMainBalanceAcctInfoService.page(page, Wrappers.query(vMainBalanceAcctInfo)));
    }


    /**
     * 通过id查询电子账簿信息表
     * @param balanceAcctId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{balanceAcctId}" )
    @PreAuthorize("@pms.hasPermission('generator_vmainbalanceacctinfo_view')" )
    public R getById(@PathVariable("balanceAcctId" ) String balanceAcctId) {
        return R.ok(vMainBalanceAcctInfoService.getById(balanceAcctId));
    }

    /**
     * 新增电子账簿信息表
     * @param vMainBalanceAcctInfo 电子账簿信息表
     * @return R
     */
    @ApiOperation(value = "新增电子账簿信息表", notes = "新增电子账簿信息表")
    @SysLog("新增电子账簿信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_vmainbalanceacctinfo_add')" )
    public R save(@RequestBody VMainBalanceAcctInfo vMainBalanceAcctInfo) {
        return R.ok(vMainBalanceAcctInfoService.save(vMainBalanceAcctInfo));
    }

    /**
     * 修改电子账簿信息表
     * @param vMainBalanceAcctInfo 电子账簿信息表
     * @return R
     */
    @ApiOperation(value = "修改电子账簿信息表", notes = "修改电子账簿信息表")
    @SysLog("修改电子账簿信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_vmainbalanceacctinfo_edit')" )
    public R updateById(@RequestBody VMainBalanceAcctInfo vMainBalanceAcctInfo) {
        return R.ok(vMainBalanceAcctInfoService.updateById(vMainBalanceAcctInfo));
    }

    /**
     * 通过id删除电子账簿信息表
     * @param balanceAcctId id
     * @return R
     */
    @ApiOperation(value = "通过id删除电子账簿信息表", notes = "通过id删除电子账簿信息表")
    @SysLog("通过id删除电子账簿信息表" )
    @DeleteMapping("/{balanceAcctId}" )
    @PreAuthorize("@pms.hasPermission('generator_vmainbalanceacctinfo_del')" )
    public R removeById(@PathVariable String balanceAcctId) {
        return R.ok(vMainBalanceAcctInfoService.removeById(balanceAcctId));
    }

}
