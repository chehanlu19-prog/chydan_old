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
import com.sunyard.woopay.service.payment.account.entity.VAccountRouteSysDefault;
import com.sunyard.woopay.service.payment.account.service.VAccountRouteSysDefaultService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 业务系统默认账户路由表
 *
 * @author pigx code generator
 * @date 2021-04-15 20:53:10
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vaccountroutesysdefault" )
@Api(value = "vaccountroutesysdefault", tags = "业务系统默认账户路由表管理")
public class VAccountRouteSysDefaultController {

    private final VAccountRouteSysDefaultService vAccountRouteSysDefaultService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vAccountRouteSysDefault 业务系统默认账户路由表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('vaccountroutesysdefault_view')" )
    public R getVAccountRouteSysDefaultPage(Page page, VAccountRouteSysDefault vAccountRouteSysDefault) {
        return R.ok(vAccountRouteSysDefaultService.pageList(page, vAccountRouteSysDefault));
    }


    /**
     * 通过id查询业务系统默认账户路由表
     * @param bizSysId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{bizSysId}" )
    @PreAuthorize("@pms.hasPermission('vaccountroutesysdefault_view')" )
    public R getById(@PathVariable("bizSysId" ) String bizSysId) {
        return R.ok(vAccountRouteSysDefaultService.getById(bizSysId));
    }

    /**
     * 新增业务系统默认账户路由表
     * @param vAccountRouteSysDefault 业务系统默认账户路由表
     * @return R
     */
    @ApiOperation(value = "新增业务系统默认账户路由表", notes = "新增业务系统默认账户路由表")
    @SysLog("新增业务系统默认账户路由表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('vaccountroutesysdefault_add')" )
    public R save(@RequestBody VAccountRouteSysDefault vAccountRouteSysDefault) {
        return R.ok(vAccountRouteSysDefaultService.saveInfo(vAccountRouteSysDefault));
    }

    /**
     * 修改业务系统默认账户路由表
     * @param vAccountRouteSysDefault 业务系统默认账户路由表
     * @return R
     */
    @ApiOperation(value = "修改业务系统默认账户路由表", notes = "修改业务系统默认账户路由表")
    @SysLog("修改业务系统默认账户路由表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('vaccountroutesysdefault_edit')" )
    public R updateById(@RequestBody VAccountRouteSysDefault vAccountRouteSysDefault) {
        return R.ok(vAccountRouteSysDefaultService.updateInfo(vAccountRouteSysDefault));
    }

    /**
     * 通过id删除业务系统默认账户路由表
     * @param bizSysId id
     * @return R
     */
    @ApiOperation(value = "通过id删除业务系统默认账户路由表", notes = "通过id删除业务系统默认账户路由表")
    @SysLog("通过id删除业务系统默认账户路由表" )
    @DeleteMapping("/{bizSysId}" )
    @PreAuthorize("@pms.hasPermission('vaccountroutesysdefault_del')" )
    public R removeById(@PathVariable String bizSysId) {
        return R.ok(vAccountRouteSysDefaultService.removeDefault(bizSysId));
    }

    /**

     * @param vAccountRouteSysDefault
     * @return
     */
    @PostMapping("/check")
    public R checkSysName(@RequestBody VAccountRouteSysDefault vAccountRouteSysDefault){
        return R.ok(vAccountRouteSysDefaultService.getCount(vAccountRouteSysDefault));
    }

}
