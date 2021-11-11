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

package com.sunyard.woopay.credit.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.credit.entity.MerchantCreditInfo;
import com.sunyard.woopay.credit.service.MerchantCreditInfoService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 商户授信信息表
 *
 * @author pigx code generator
 * @date 2021-11-11 09:01:11
 */
@RestController
@AllArgsConstructor
@RequestMapping("/merchantcreditinfo" )
@Api(value = "merchantcreditinfo", tags = "商户授信信息表管理")
public class MerchantCreditInfoController {

    private final  MerchantCreditInfoService merchantCreditInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param merchantCreditInfo 商户授信信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('credit_merchantcreditinfo_view')" )
    public R getMerchantCreditInfoPage(Page page, MerchantCreditInfo merchantCreditInfo) {
        return R.ok(merchantCreditInfoService.page(page, Wrappers.query(merchantCreditInfo)));
    }


    /**
     * 通过id查询商户授信信息表
     * @param merchantCreditId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{merchantCreditId}" )
    @PreAuthorize("@pms.hasPermission('credit_merchantcreditinfo_view')" )
    public R getById(@PathVariable("merchantCreditId" ) String merchantCreditId) {
        return R.ok(merchantCreditInfoService.getById(merchantCreditId));
    }

    /**
     * 新增商户授信信息表
     * @param merchantCreditInfo 商户授信信息表
     * @return R
     */
    @ApiOperation(value = "新增商户授信信息表", notes = "新增商户授信信息表")
    @SysLog("新增商户授信信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('credit_merchantcreditinfo_add')" )
    public R save(@RequestBody MerchantCreditInfo merchantCreditInfo) {
        return R.ok(merchantCreditInfoService.save(merchantCreditInfo));
    }

    /**
     * 修改商户授信信息表
     * @param merchantCreditInfo 商户授信信息表
     * @return R
     */
    @ApiOperation(value = "修改商户授信信息表", notes = "修改商户授信信息表")
    @SysLog("修改商户授信信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('credit_merchantcreditinfo_edit')" )
    public R updateById(@RequestBody MerchantCreditInfo merchantCreditInfo) {
        return R.ok(merchantCreditInfoService.updateById(merchantCreditInfo));
    }

    /**
     * 通过id删除商户授信信息表
     * @param merchantCreditId id
     * @return R
     */
    @ApiOperation(value = "通过id删除商户授信信息表", notes = "通过id删除商户授信信息表")
    @SysLog("通过id删除商户授信信息表" )
    @DeleteMapping("/{merchantCreditId}" )
    @PreAuthorize("@pms.hasPermission('credit_merchantcreditinfo_del')" )
    public R removeById(@PathVariable String merchantCreditId) {
        return R.ok(merchantCreditInfoService.removeById(merchantCreditId));
    }

}
