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
import com.sunyard.woopay.credit.entity.MerchantApply;
import com.sunyard.woopay.credit.service.MerchantApplyService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 商户进件申请表
 *
 * @author pigx code generator
 * @date 2021-11-11 09:07:32
 */
@RestController
@AllArgsConstructor
@RequestMapping("/merchantapply" )
@Api(value = "merchantapply", tags = "商户进件申请表管理")
public class MerchantApplyController {

    private final  MerchantApplyService merchantApplyService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param merchantApply 商户进件申请表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('credit_merchantapply_view')" )
    public R getMerchantApplyPage(Page page, MerchantApply merchantApply) {
        return R.ok(merchantApplyService.page(page, Wrappers.query(merchantApply)));
    }


    /**
     * 通过id查询商户进件申请表
     * @param merchantApplyId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{merchantApplyId}" )
    @PreAuthorize("@pms.hasPermission('credit_merchantapply_view')" )
    public R getById(@PathVariable("merchantApplyId" ) String merchantApplyId) {
        return R.ok(merchantApplyService.getById(merchantApplyId));
    }

    /**
     * 新增商户进件申请表
     * @param merchantApply 商户进件申请表
     * @return R
     */
    @ApiOperation(value = "新增商户进件申请表", notes = "新增商户进件申请表")
    @SysLog("新增商户进件申请表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('credit_merchantapply_add')" )
    public R save(@RequestBody MerchantApply merchantApply) {
        return R.ok(merchantApplyService.save(merchantApply));
    }

    /**
     * 修改商户进件申请表
     * @param merchantApply 商户进件申请表
     * @return R
     */
    @ApiOperation(value = "修改商户进件申请表", notes = "修改商户进件申请表")
    @SysLog("修改商户进件申请表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('credit_merchantapply_edit')" )
    public R updateById(@RequestBody MerchantApply merchantApply) {
        return R.ok(merchantApplyService.updateById(merchantApply));
    }

    /**
     * 通过id删除商户进件申请表
     * @param merchantApplyId id
     * @return R
     */
    @ApiOperation(value = "通过id删除商户进件申请表", notes = "通过id删除商户进件申请表")
    @SysLog("通过id删除商户进件申请表" )
    @DeleteMapping("/{merchantApplyId}" )
    @PreAuthorize("@pms.hasPermission('credit_merchantapply_del')" )
    public R removeById(@PathVariable String merchantApplyId) {
        return R.ok(merchantApplyService.removeById(merchantApplyId));
    }

}
