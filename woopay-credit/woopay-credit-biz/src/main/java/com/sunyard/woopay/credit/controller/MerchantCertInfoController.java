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
import com.sunyard.woopay.credit.entity.MerchantCertInfo;
import com.sunyard.woopay.credit.service.MerchantCertInfoService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 商户证件信息表
 *
 * @author pigx code generator
 * @date 2021-11-11 09:01:07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/merchantcertinfo" )
@Api(value = "merchantcertinfo", tags = "商户证件信息表管理")
public class MerchantCertInfoController {

    private final  MerchantCertInfoService merchantCertInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param merchantCertInfo 商户证件信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('credit_merchantcertinfo_view')" )
    public R getMerchantCertInfoPage(Page page, MerchantCertInfo merchantCertInfo) {
        return R.ok(merchantCertInfoService.page(page, Wrappers.query(merchantCertInfo)));
    }


    /**
     * 通过id查询商户证件信息表
     * @param merchantCertId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{merchantCertId}" )
    @PreAuthorize("@pms.hasPermission('credit_merchantcertinfo_view')" )
    public R getById(@PathVariable("merchantCertId" ) String merchantCertId) {
        return R.ok(merchantCertInfoService.getById(merchantCertId));
    }

    /**
     * 新增商户证件信息表
     * @param merchantCertInfo 商户证件信息表
     * @return R
     */
    @ApiOperation(value = "新增商户证件信息表", notes = "新增商户证件信息表")
    @SysLog("新增商户证件信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('credit_merchantcertinfo_add')" )
    public R save(@RequestBody MerchantCertInfo merchantCertInfo) {
        return R.ok(merchantCertInfoService.save(merchantCertInfo));
    }

    /**
     * 修改商户证件信息表
     * @param merchantCertInfo 商户证件信息表
     * @return R
     */
    @ApiOperation(value = "修改商户证件信息表", notes = "修改商户证件信息表")
    @SysLog("修改商户证件信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('credit_merchantcertinfo_edit')" )
    public R updateById(@RequestBody MerchantCertInfo merchantCertInfo) {
        return R.ok(merchantCertInfoService.updateById(merchantCertInfo));
    }

    /**
     * 通过id删除商户证件信息表
     * @param merchantCertId id
     * @return R
     */
    @ApiOperation(value = "通过id删除商户证件信息表", notes = "通过id删除商户证件信息表")
    @SysLog("通过id删除商户证件信息表" )
    @DeleteMapping("/{merchantCertId}" )
    @PreAuthorize("@pms.hasPermission('credit_merchantcertinfo_del')" )
    public R removeById(@PathVariable String merchantCertId) {
        return R.ok(merchantCertInfoService.removeById(merchantCertId));
    }

}
