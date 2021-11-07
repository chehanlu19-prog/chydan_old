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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.account.service.VMerchantApplyDetailService;
import com.sunyard.woopay.service.payment.entity.VMerchantApplyDetail;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 二级商户进件申请明细表
 *
 * @author hwx
 * @date 2021-03-18 10:50:32
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vmerchantapplydetail" )
@Api(value = "vmerchantapplydetail", tags = "二级商户进件申请明细表管理")
public class VMerchantApplyDetailController {

    private final VMerchantApplyDetailService vMerchantApplyDetailService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vMerchantApplyDetail 二级商户进件申请明细表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_vmerchantapplydetail_view')" )
    public R getVMerchantApplyDetailPage(Page page, VMerchantApplyDetail vMerchantApplyDetail) {
        return R.ok(vMerchantApplyDetailService.page(page, Wrappers.query(vMerchantApplyDetail)));
    }


    /**
     * 通过id查询二级商户进件申请明细表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_vmerchantapplydetail_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(vMerchantApplyDetailService.getById(id));
    }

    /**
     * 新增二级商户进件申请明细表
     * @param vMerchantApplyDetail 二级商户进件申请明细表
     * @return R
     */
    @ApiOperation(value = "新增二级商户进件申请明细表", notes = "新增二级商户进件申请明细表")
    @SysLog("新增二级商户进件申请明细表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_vmerchantapplydetail_add')" )
    public R save(@RequestBody VMerchantApplyDetail vMerchantApplyDetail) {
        return R.ok(vMerchantApplyDetailService.save(vMerchantApplyDetail));
    }

    /**
     * 修改二级商户进件申请明细表
     * @param vMerchantApplyDetail 二级商户进件申请明细表
     * @return R
     */
    @ApiOperation(value = "修改二级商户进件申请明细表", notes = "修改二级商户进件申请明细表")
    @SysLog("修改二级商户进件申请明细表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_vmerchantapplydetail_edit')" )
    public R updateById(@RequestBody VMerchantApplyDetail vMerchantApplyDetail) {
        return R.ok(vMerchantApplyDetailService.updateById(vMerchantApplyDetail));
    }

    /**
     * 通过id删除二级商户进件申请明细表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除二级商户进件申请明细表", notes = "通过id删除二级商户进件申请明细表")
    @SysLog("通过id删除二级商户进件申请明细表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_vmerchantapplydetail_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(vMerchantApplyDetailService.removeById(id));
    }

    /**
     * 通过applyId查询二级商户进件申请明细表
     * @param applyId applyId
     * @return R
     */
    @GetMapping("/merchant/{applyId}" )
    public R getByApplyId(@PathVariable("applyId" ) String applyId) {
        return R.ok(vMerchantApplyDetailService.getByApplyId(applyId));
    }


}
