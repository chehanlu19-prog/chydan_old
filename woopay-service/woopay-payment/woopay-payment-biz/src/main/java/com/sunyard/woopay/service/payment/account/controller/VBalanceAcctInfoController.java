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
import com.sunyard.woopay.service.payment.account.service.VBalanceAcctInfoService;
import com.sunyard.woopay.service.payment.dto.VBalanceAcctDto;
import com.sunyard.woopay.service.payment.entity.VBalanceAcctInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 电子账簿信息表
 *
 * @author hwx
 * @date 2021-03-18 10:50:25
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vbalanceacctinfo" )
@Api(value = "vbalanceacctinfo", tags = "电子账簿信息表管理")
public class VBalanceAcctInfoController {

    private final VBalanceAcctInfoService vBalanceAcctInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vBalanceAcctInfo 电子账簿信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_vbalanceacctinfo_view')" )
    public R getVBalanceAcctInfoPage(Page page, VBalanceAcctDto vBalanceAcctInfo) {
        return R.ok(vBalanceAcctInfoService.pageList(page, vBalanceAcctInfo));
    }


    /**
     * 通过id查询电子账簿信息表
     * @param balanceAcctId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{balanceAcctId}" )
    @PreAuthorize("@pms.hasPermission('base_vbalanceacctinfo_view')" )
    public R getById(@PathVariable("balanceAcctId " ) String balanceAcctId) {
        return R.ok(vBalanceAcctInfoService.getById(balanceAcctId));
    }

    /**
     * 新增电子账簿信息表
     * @param vBalanceAcctInfo 电子账簿信息表
     * @return R
     */
    @ApiOperation(value = "新增电子账簿信息表", notes = "新增电子账簿信息表")
    @SysLog("新增电子账簿信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_vbalanceacctinfo_add')" )
    public R save(@RequestBody VBalanceAcctInfo vBalanceAcctInfo) {
        return R.ok(vBalanceAcctInfoService.save(vBalanceAcctInfo));
    }

    /**
     * 修改电子账簿信息表
     * @param vBalanceAcctInfo 电子账簿信息表
     * @return R
     */
    @ApiOperation(value = "修改电子账簿信息表", notes = "修改电子账簿信息表")
    @SysLog("修改电子账簿信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_vbalanceacctinfo_edit')" )
    public R updateById(@RequestBody VBalanceAcctInfo vBalanceAcctInfo) {
        return R.ok(vBalanceAcctInfoService.updateById(vBalanceAcctInfo));
    }

    /**
     * 通过id删除电子账簿信息表
     * @param balanceAcctId  id
     * @return R
     */
    @ApiOperation(value = "通过id删除电子账簿信息表", notes = "通过id删除电子账簿信息表")
    @SysLog("通过id删除电子账簿信息表" )
    @DeleteMapping("/{balanceAcctId}" )
    @PreAuthorize("@pms.hasPermission('base_vbalanceacctinfo_del')" )
    public R removeById(@PathVariable String balanceAcctId) {
        return R.ok(vBalanceAcctInfoService.removeById(balanceAcctId));
    }

}
