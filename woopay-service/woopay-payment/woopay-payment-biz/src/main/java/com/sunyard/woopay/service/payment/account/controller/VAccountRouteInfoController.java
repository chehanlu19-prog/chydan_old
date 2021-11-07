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
import com.sunyard.woopay.service.payment.account.entity.VAccountRouteInfo;
import com.sunyard.woopay.service.payment.account.service.VAccountRouteInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 账户路由信息表
 *
 * @author pigx code generator
 * @date 2021-03-24 10:24:11
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vaccountrouteinfo" )
@Api(value = "vaccountrouteinfo", tags = "账户路由信息表管理")
public class VAccountRouteInfoController {

    private final VAccountRouteInfoService vAccountRouteInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vAccountRouteInfo 账户路由信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('account_vaccountrouteinfo_view')" )
    public R getVAccountRouteInfoPage(Page page, VAccountRouteInfo vAccountRouteInfo) {
        return R.ok(vAccountRouteInfoService.pageListAll(page, vAccountRouteInfo));
    }


    /**
     * 通过id查询账户路由信息表
     * @param accountRouteId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{accountRouteId}" )
    @PreAuthorize("@pms.hasPermission('account_vaccountrouteinfo_view')" )
    public R getById(@PathVariable("accountRouteId" ) String accountRouteId) {
        return R.ok(vAccountRouteInfoService.getByAccountRouteId(accountRouteId));
    }

    /**
     * 新增账户路由信息表
     * @param vAccountRouteInfo 账户路由信息表
     * @return R
     */
    @ApiOperation(value = "新增账户路由信息表", notes = "新增账户路由信息表")
    @SysLog("新增账户路由信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('account_vaccountrouteinfo_add')" )
    public R save(@RequestBody VAccountRouteInfo vAccountRouteInfo) {
        return R.ok(vAccountRouteInfoService.saveInfo(vAccountRouteInfo));
    }

    /**
     * 修改账户路由信息表
     * @param vAccountRouteInfo 账户路由信息表
     * @return R
     */
    @ApiOperation(value = "修改账户路由信息表", notes = "修改账户路由信息表")
    @SysLog("修改账户路由信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('account_vaccountrouteinfo_edit')" )
    public R updateById(@RequestBody VAccountRouteInfo vAccountRouteInfo) {
        return R.ok(vAccountRouteInfoService.updateInfo(vAccountRouteInfo));
    }

    /**
     * 通过id删除账户路由信息表
     * @param accountRouteId id
     * @return R
     */
    @ApiOperation(value = "通过id删除账户路由信息表", notes = "通过id删除账户路由信息表")
    @SysLog("通过id删除账户路由信息表" )
    @DeleteMapping("/{accountRouteId}" )
    @PreAuthorize("@pms.hasPermission('account_vaccountrouteinfo_del')" )
    public R removeById(@PathVariable String accountRouteId) {
        return R.ok(vAccountRouteInfoService.deleteByAccRouteId(accountRouteId));
    }

    /**
     * 获取账户路由数据字典
     * @param bizSysId
     * @return
     */
    @GetMapping("/getAccountRouteName")
    public R getAccountRouteName(@Param("bizSysId") String bizSysId){
        if("1".equals(bizSysId)){
            bizSysId="";
        }
        return R.ok(vAccountRouteInfoService.getAccountRouteName(bizSysId));
    }

    /**
     * 校验名字是否重复
     * @param vAccountRouteInfo
     * @return
     */
    @PostMapping("/check")
    public R check(@RequestBody VAccountRouteInfo vAccountRouteInfo){
        return R.ok(vAccountRouteInfoService.getCount(vAccountRouteInfo));
    }

}
