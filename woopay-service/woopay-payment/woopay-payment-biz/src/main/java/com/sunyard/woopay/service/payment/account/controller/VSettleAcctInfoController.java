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
import com.sunyard.woopay.service.payment.account.service.VSettleAcctInfoService;
import com.sunyard.woopay.service.payment.entity.VSettleAcctInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 绑定账户信息表
 *
 * @author hwx
 * @date 2021-03-18 10:50:13
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vsettleacctinfo" )
@Api(value = "vsettleacctinfo", tags = "绑定账户信息表管理")
public class VSettleAcctInfoController {

    private final VSettleAcctInfoService vSettleAcctInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vSettleAcctInfo 绑定账户信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_vsettleacctinfo_view')" )
    public R getVSettleAcctInfoPage(Page page, VSettleAcctInfo vSettleAcctInfo) {
        return R.ok(vSettleAcctInfoService.pageList(page, vSettleAcctInfo));
    }


    /**
     * 通过id查询绑定账户信息表
     * @param settleAcctId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{settleAcctId}" )
    @PreAuthorize("@pms.hasPermission('base_vsettleacctinfo_view')" )
    public R getById(@PathVariable("settleAcctId" ) String settleAcctId) {
        return R.ok(vSettleAcctInfoService.getById(settleAcctId));
    }

    /**
     * 新增绑定账户信息表
     * @param vSettleAcctInfo 绑定账户信息表
     * @return R
     */
    @ApiOperation(value = "新增绑定账户信息表", notes = "新增绑定账户信息表")
    @SysLog("新增绑定账户信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_vsettleacctinfo_add')" )
    public R save(@RequestBody VSettleAcctInfo vSettleAcctInfo) {
        return R.ok(vSettleAcctInfoService.save(vSettleAcctInfo));
    }

    /**
     * 修改绑定账户信息表
     * @param vSettleAcctInfo 绑定账户信息表
     * @return R
     */
    @ApiOperation(value = "修改绑定账户信息表", notes = "修改绑定账户信息表")
    @SysLog("修改绑定账户信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_vsettleacctinfo_edit')" )
    public R updateById(@RequestBody VSettleAcctInfo vSettleAcctInfo) {
        return R.ok(vSettleAcctInfoService.updateById(vSettleAcctInfo));
    }

    /**
     * 通过id删除绑定账户信息表
     * @param settleAcctId id
     * @return R
     */
    @ApiOperation(value = "通过id删除绑定账户信息表", notes = "通过id删除绑定账户信息表")
    @SysLog("通过id删除绑定账户信息表" )
    @DeleteMapping("/{settleAcctId}" )
    @PreAuthorize("@pms.hasPermission('base_vsettleacctinfo_del')" )
    public R removeById(@PathVariable String settleAcctId) {
        return R.ok(vSettleAcctInfoService.removeById(settleAcctId));
    }

}
