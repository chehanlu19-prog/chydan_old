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
import com.sunyard.woopay.service.account.entity.VAcctSumInfo;
import com.sunyard.woopay.service.account.service.VAcctSumInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 虚拟账务每日交易汇总表
 *
 * @author daoq.c
 * @date 2021-08-16 11:32:02
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vacctsuminfo" )
@Api(value = "vacctsuminfo", tags = "虚拟账务每日交易汇总表管理")
public class VAcctSumInfoController {

    private final VAcctSumInfoService vAcctSumInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vAcctSumInfo 虚拟账务每日交易汇总表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('biz_vacctsuminfo_view')" )
    public R getVAcctSumInfoPage(Page page, VAcctSumInfo vAcctSumInfo) {
        return R.ok(vAcctSumInfoService.page(page, Wrappers.query(vAcctSumInfo)));
    }


    /**
     * 通过id查询虚拟账务每日交易汇总表
     * @param acctDate id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{acctDate}" )
    @PreAuthorize("@pms.hasPermission('biz_vacctsuminfo_view')" )
    public R getById(@PathVariable("acctDate" ) String acctDate) {
        return R.ok(vAcctSumInfoService.getById(acctDate));
    }

    /**
     * 新增虚拟账务每日交易汇总表
     * @param vAcctSumInfo 虚拟账务每日交易汇总表
     * @return R
     */
    @ApiOperation(value = "新增虚拟账务每日交易汇总表", notes = "新增虚拟账务每日交易汇总表")
    @SysLog("新增虚拟账务每日交易汇总表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('biz_vacctsuminfo_add')" )
    public R save(@RequestBody VAcctSumInfo vAcctSumInfo) {
        return R.ok(vAcctSumInfoService.save(vAcctSumInfo));
    }

    /**
     * 修改虚拟账务每日交易汇总表
     * @param vAcctSumInfo 虚拟账务每日交易汇总表
     * @return R
     */
    @ApiOperation(value = "修改虚拟账务每日交易汇总表", notes = "修改虚拟账务每日交易汇总表")
    @SysLog("修改虚拟账务每日交易汇总表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('biz_vacctsuminfo_edit')" )
    public R updateById(@RequestBody VAcctSumInfo vAcctSumInfo) {
        return R.ok(vAcctSumInfoService.updateById(vAcctSumInfo));
    }

    /**
     * 通过id删除虚拟账务每日交易汇总表
     * @param acctDate id
     * @return R
     */
    @ApiOperation(value = "通过id删除虚拟账务每日交易汇总表", notes = "通过id删除虚拟账务每日交易汇总表")
    @SysLog("通过id删除虚拟账务每日交易汇总表" )
    @DeleteMapping("/{acctDate}" )
    @PreAuthorize("@pms.hasPermission('biz_vacctsuminfo_del')" )
    public R removeById(@PathVariable String acctDate) {
        return R.ok(vAcctSumInfoService.removeById(acctDate));
    }

}
