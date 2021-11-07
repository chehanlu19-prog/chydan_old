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
import com.sunyard.woopay.service.payment.account.entity.VAccountRouteUsrDefault;
import com.sunyard.woopay.service.payment.account.service.VAccountRouteUsrDefaultService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 用户默认账户路由表
 *
 * @author pigx code generator
 * @date 2021-03-24 10:24:18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vaccountrouteusrdefault" )
@Api(value = "vaccountrouteusrdefault", tags = "用户默认账户路由表管理")
public class VAccountRouteUsrDefaultController {

    private final VAccountRouteUsrDefaultService vAccountRouteUsrDefaultService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vAccountRouteUsrDefault 用户默认账户路由表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('vaccountrouteusrdefault_view')" )
    public R getVAccountRouteUsrDefaultPage(Page page, VAccountRouteUsrDefault vAccountRouteUsrDefault) {
        return R.ok(vAccountRouteUsrDefaultService.pageList(page, vAccountRouteUsrDefault));
    }


    /**
     * 通过id查询用户默认账户路由表
     * @param bizUsrId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{bizUsrId}" )
    @PreAuthorize("@pms.hasPermission('vaccountrouteusrdefault_view')" )
    public R getById(@PathVariable("bizUsrId" ) String bizUsrId) {
        return R.ok(vAccountRouteUsrDefaultService.getById(bizUsrId));
    }

    /**
     * 新增用户默认账户路由表
     * @param vAccountRouteUsrDefault 用户默认账户路由表
     * @return R
     */
    @ApiOperation(value = "新增用户默认账户路由表", notes = "新增用户默认账户路由表")
    @SysLog("新增用户默认账户路由表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('vaccountrouteusrdefault_add')" )
    public R save(@RequestBody VAccountRouteUsrDefault vAccountRouteUsrDefault) {
        return R.ok(vAccountRouteUsrDefaultService.saveInfo(vAccountRouteUsrDefault));
    }

    /**
     * 修改用户默认账户路由表
     * @param vAccountRouteUsrDefault 用户默认账户路由表
     * @return R
     */
    @ApiOperation(value = "修改用户默认账户路由表", notes = "修改用户默认账户路由表")
    @SysLog("修改用户默认账户路由表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('vaccountrouteusrdefault_edit')" )
    public R updateById(@RequestBody VAccountRouteUsrDefault vAccountRouteUsrDefault) {
        return R.ok(vAccountRouteUsrDefaultService.updateInfo(vAccountRouteUsrDefault));
    }

    /**
     * 通过id删除用户默认账户路由表
     * @param bizUsrId id
     * @return R
     */
    @ApiOperation(value = "通过id删除用户默认账户路由表", notes = "通过id删除用户默认账户路由表")
    @SysLog("通过id删除用户默认账户路由表" )
    @DeleteMapping("/{bizUsrId}" )
    @PreAuthorize("@pms.hasPermission('vaccountrouteusrdefault_del')" )
    public R removeById(@PathVariable String bizUsrId) {
        return R.ok(vAccountRouteUsrDefaultService.removeDefault(bizUsrId));
    }

    /**

     * @param vAccountRouteUsrDefault
     * @return
     */
    @PostMapping("/check")
    public R checkSysName(@RequestBody VAccountRouteUsrDefault vAccountRouteUsrDefault){
        return R.ok(vAccountRouteUsrDefaultService.getCount(vAccountRouteUsrDefault));
    }

}
