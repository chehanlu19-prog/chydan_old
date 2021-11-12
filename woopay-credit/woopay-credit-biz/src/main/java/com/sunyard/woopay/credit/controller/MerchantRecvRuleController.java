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
import com.sunyard.woopay.credit.entity.MerchantRecvRule;
import com.sunyard.woopay.credit.service.MerchantRecvRuleService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 商户收款规则表
 *
 * @author pigx code generator
 * @date 2021-11-11 09:02:27
 */
@RestController
@AllArgsConstructor
@RequestMapping("/merchantrecvrule" )
@Api(value = "merchantrecvrule", tags = "商户收款规则表管理")
public class MerchantRecvRuleController {

    private final  MerchantRecvRuleService merchantRecvRuleService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param merchantRecvRule 商户收款规则表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('credit_merchantrecvrule_view')" )
    public R getMerchantRecvRulePage(Page page, MerchantRecvRule merchantRecvRule) {
        return R.ok(merchantRecvRuleService.page(page, Wrappers.query(merchantRecvRule)));
    }


    /**
     * 通过id查询商户收款规则表
     * @param merchantAcctId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{merchantAcctId}" )
    @PreAuthorize("@pms.hasPermission('credit_merchantrecvrule_view')" )
    public R getById(@PathVariable("merchantAcctId" ) String merchantAcctId) {
        return R.ok(merchantRecvRuleService.getById(merchantAcctId));
    }

    /**
     * 新增商户收款规则表
     * @param merchantRecvRule 商户收款规则表
     * @return R
     */
    @ApiOperation(value = "新增商户收款规则表", notes = "新增商户收款规则表")
    @SysLog("新增商户收款规则表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('credit_merchantrecvrule_add')" )
    public R save(@RequestBody MerchantRecvRule merchantRecvRule) {
        return R.ok(merchantRecvRuleService.save(merchantRecvRule));
    }

    /**
     * 修改商户收款规则表
     * @param merchantRecvRule 商户收款规则表
     * @return R
     */
    @ApiOperation(value = "修改商户收款规则表", notes = "修改商户收款规则表")
    @SysLog("修改商户收款规则表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('credit_merchantrecvrule_edit')" )
    public R updateById(@RequestBody MerchantRecvRule merchantRecvRule) {
        return R.ok(merchantRecvRuleService.updateById(merchantRecvRule));
    }

    /**
     * 通过id删除商户收款规则表
     * @param merchantAcctId id
     * @return R
     */
    @ApiOperation(value = "通过id删除商户收款规则表", notes = "通过id删除商户收款规则表")
    @SysLog("通过id删除商户收款规则表" )
    @DeleteMapping("/{merchantAcctId}" )
    @PreAuthorize("@pms.hasPermission('credit_merchantrecvrule_del')" )
    public R removeById(@PathVariable String merchantAcctId) {
        return R.ok(merchantRecvRuleService.removeById(merchantAcctId));
    }

}
