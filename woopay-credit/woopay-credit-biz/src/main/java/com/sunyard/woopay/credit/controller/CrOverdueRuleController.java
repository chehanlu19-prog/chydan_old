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
import com.sunyard.woopay.credit.entity.CrOverdueRule;
import com.sunyard.woopay.credit.service.CrOverdueRuleService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 逾期费用规则表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:17
 */
@RestController
@AllArgsConstructor
@RequestMapping("/croverduerule" )
@Api(value = "croverduerule", tags = "逾期费用规则表管理")
public class CrOverdueRuleController {

    private final  CrOverdueRuleService crOverdueRuleService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param crOverdueRule 逾期费用规则表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('credit_croverduerule_view')" )
    public R getCrOverdueRulePage(Page page, CrOverdueRule crOverdueRule) {
        return R.ok(crOverdueRuleService.page(page, Wrappers.query(crOverdueRule)));
    }


    /**
     * 通过id查询逾期费用规则表
     * @param overdueRuleId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{overdueRuleId}" )
    @PreAuthorize("@pms.hasPermission('credit_croverduerule_view')" )
    public R getById(@PathVariable("overdueRuleId" ) String overdueRuleId) {
        return R.ok(crOverdueRuleService.getById(overdueRuleId));
    }

    /**
     * 新增逾期费用规则表
     * @param crOverdueRule 逾期费用规则表
     * @return R
     */
    @ApiOperation(value = "新增逾期费用规则表", notes = "新增逾期费用规则表")
    @SysLog("新增逾期费用规则表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('credit_croverduerule_add')" )
    public R save(@RequestBody CrOverdueRule crOverdueRule) {
        return R.ok(crOverdueRuleService.save(crOverdueRule));
    }

    /**
     * 修改逾期费用规则表
     * @param crOverdueRule 逾期费用规则表
     * @return R
     */
    @ApiOperation(value = "修改逾期费用规则表", notes = "修改逾期费用规则表")
    @SysLog("修改逾期费用规则表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('credit_croverduerule_edit')" )
    public R updateById(@RequestBody CrOverdueRule crOverdueRule) {
        return R.ok(crOverdueRuleService.updateById(crOverdueRule));
    }

    /**
     * 通过id删除逾期费用规则表
     * @param overdueRuleId id
     * @return R
     */
    @ApiOperation(value = "通过id删除逾期费用规则表", notes = "通过id删除逾期费用规则表")
    @SysLog("通过id删除逾期费用规则表" )
    @DeleteMapping("/{overdueRuleId}" )
    @PreAuthorize("@pms.hasPermission('credit_croverduerule_del')" )
    public R removeById(@PathVariable String overdueRuleId) {
        return R.ok(crOverdueRuleService.removeById(overdueRuleId));
    }

}
