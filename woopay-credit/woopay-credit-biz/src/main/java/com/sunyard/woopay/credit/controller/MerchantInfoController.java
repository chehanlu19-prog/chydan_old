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
import com.sunyard.woopay.credit.entity.MerchantInfo;
import com.sunyard.woopay.credit.service.MerchantInfoService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 商户基本信息表
 *
 * @author pigx code generator
 * @date 2021-11-11 09:00:55
 */
@RestController
@AllArgsConstructor
@RequestMapping("/merchantinfo" )
@Api(value = "merchantinfo", tags = "商户基本信息表管理")
public class MerchantInfoController {

    private final  MerchantInfoService merchantInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param merchantInfo 商户基本信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('credit_merchantinfo_view')" )
    public R getMerchantInfoPage(Page page, MerchantInfo merchantInfo) {
        return R.ok(merchantInfoService.page(page, Wrappers.query(merchantInfo)));
    }


    /**
     * 通过id查询商户基本信息表
     * @param merchantId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{merchantId}" )
    @PreAuthorize("@pms.hasPermission('credit_merchantinfo_view')" )
    public R getById(@PathVariable("merchantId" ) Integer merchantId) {
        return R.ok(merchantInfoService.getById(merchantId));
    }

    /**
     * 新增商户基本信息表
     * @param merchantInfo 商户基本信息表
     * @return R
     */
    @ApiOperation(value = "新增商户基本信息表", notes = "新增商户基本信息表")
    @SysLog("新增商户基本信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('credit_merchantinfo_add')" )
    public R save(@RequestBody MerchantInfo merchantInfo) {
        return R.ok(merchantInfoService.save(merchantInfo));
    }

    /**
     * 修改商户基本信息表
     * @param merchantInfo 商户基本信息表
     * @return R
     */
    @ApiOperation(value = "修改商户基本信息表", notes = "修改商户基本信息表")
    @SysLog("修改商户基本信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('credit_merchantinfo_edit')" )
    public R updateById(@RequestBody MerchantInfo merchantInfo) {
        return R.ok(merchantInfoService.updateById(merchantInfo));
    }

    /**
     * 通过id删除商户基本信息表
     * @param merchantId id
     * @return R
     */
    @ApiOperation(value = "通过id删除商户基本信息表", notes = "通过id删除商户基本信息表")
    @SysLog("通过id删除商户基本信息表" )
    @DeleteMapping("/{merchantId}" )
    @PreAuthorize("@pms.hasPermission('credit_merchantinfo_del')" )
    public R removeById(@PathVariable Integer merchantId) {
        return R.ok(merchantInfoService.removeById(merchantId));
    }

}
