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
import com.sunyard.woopay.service.payment.account.entity.VAccountSystemInfo;
import com.sunyard.woopay.service.payment.account.service.VAccountSystemInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 外部账户系统表
 *
 * @author pigx code generator
 * @date 2021-03-24 10:24:22
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vaccountsysteminfo" )
@Api(value = "vaccountsysteminfo", tags = "外部账户系统表管理")
public class VAccountSystemInfoController {

    private final VAccountSystemInfoService vAccountSystemInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vAccountSystemInfo 外部账户系统表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('account_vaccountsysteminfo_view')" )
    public R getVAccountSystemInfoPage(Page page, VAccountSystemInfo vAccountSystemInfo) {
        return R.ok(vAccountSystemInfoService.pageListAll(page,vAccountSystemInfo));
    }


    /**
     * 通过id查询外部账户系统表
     * @param accountSysId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{accountSysId}" )
    @PreAuthorize("@pms.hasPermission('account_vaccountsysteminfo_view')" )
    public R getById(@PathVariable("accountSysId" ) String accountSysId) {
        return R.ok(vAccountSystemInfoService.getById(accountSysId));
    }

    /**
     * 新增外部账户系统表
     * @param vAccountSystemInfo 外部账户系统表
     * @return R
     */
    @ApiOperation(value = "新增外部账户系统表", notes = "新增外部账户系统表")
    @SysLog("新增外部账户系统表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('account_vaccountsysteminfo_add')" )
    public R save(@RequestBody VAccountSystemInfo vAccountSystemInfo) {
        return R.ok(vAccountSystemInfoService.saveInfo(vAccountSystemInfo));
    }

    /**
     * 修改外部账户系统表
     * @param vAccountSystemInfo 外部账户系统表
     * @return R
     */
    @ApiOperation(value = "修改外部账户系统表", notes = "修改外部账户系统表")
    @SysLog("修改外部账户系统表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('account_vaccountsysteminfo_edit')" )
    public R updateById(@RequestBody VAccountSystemInfo vAccountSystemInfo) {
        return R.ok(vAccountSystemInfoService.updateInfo(vAccountSystemInfo));
    }

    /**
     * 通过id删除外部账户系统表
     * @param accountSysId id
     * @return R
     */
    @ApiOperation(value = "通过id删除外部账户系统表", notes = "通过id删除外部账户系统表")
    @SysLog("通过id删除外部账户系统表" )
    @DeleteMapping("/{accountSysId}" )
    @PreAuthorize("@pms.hasPermission('account_vaccountsysteminfo_del')" )
    public R removeById(@PathVariable String accountSysId) {
        return R.ok(vAccountSystemInfoService.removeByAccSysId(accountSysId));
    }

    /**
     * 获取外部账户系统下拉框
     * @param accountSysId
     * @return
     */
    @GetMapping("/accountSysSelect/getAccountSystemName")
    public R getAccountSystemName(@Param("accountSysId")String accountSysId){
        return R.ok(vAccountSystemInfoService.getAccountSystemName(accountSysId));
    }

    /**
     * 校验名字是否重复
     * @param vAccountSystemInfo
     * @return
     */
    @PostMapping("/check")
    public R checkSysName(@RequestBody VAccountSystemInfo vAccountSystemInfo){
        return R.ok(vAccountSystemInfoService.getCount(vAccountSystemInfo));
    }

}
