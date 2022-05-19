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
import com.sunyard.woopay.credit.entity.CrFunderCntFeeRule;
import com.sunyard.woopay.credit.service.CrFunderCntFeeRuleService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资方计费规则
 *
 * @author pigx code generator
 * @date 2022-05-19 14:43:45
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/crfundercntfeerule" )
@Api(value = "crfundercntfeerule", tags = "资方计费规则管理")
public class CrFunderCntFeeRuleController {

    private final  CrFunderCntFeeRuleService crFunderCntFeeRuleService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param crFunderCntFeeRule 资方计费规则
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_crfundercntfeerule_view')" )
    public R getCrFunderCntFeeRulePage(Page page, CrFunderCntFeeRule crFunderCntFeeRule) {
        return R.ok(crFunderCntFeeRuleService.page(page, Wrappers.query(crFunderCntFeeRule)));
    }


    /**
     * 通过id查询资方计费规则
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_crfundercntfeerule_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(crFunderCntFeeRuleService.getById(id));
    }

    /**
     * 新增资方计费规则
     * @param crFunderCntFeeRule 资方计费规则
     * @return R
     */
    @ApiOperation(value = "新增资方计费规则", notes = "新增资方计费规则")
    @SysLog("新增资方计费规则" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_crfundercntfeerule_add')" )
    public R save(@RequestBody CrFunderCntFeeRule crFunderCntFeeRule) {
        return R.ok(crFunderCntFeeRuleService.save(crFunderCntFeeRule));
    }

    /**
     * 修改资方计费规则
     * @param crFunderCntFeeRule 资方计费规则
     * @return R
     */
    @ApiOperation(value = "修改资方计费规则", notes = "修改资方计费规则")
    @SysLog("修改资方计费规则" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_crfundercntfeerule_edit')" )
    public R updateById(@RequestBody CrFunderCntFeeRule crFunderCntFeeRule) {
        return R.ok(crFunderCntFeeRuleService.updateById(crFunderCntFeeRule));
    }

    /**
     * 通过id删除资方计费规则
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除资方计费规则", notes = "通过id删除资方计费规则")
    @SysLog("通过id删除资方计费规则" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_crfundercntfeerule_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(crFunderCntFeeRuleService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param crFunderCntFeeRule 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_crfundercntfeerule_export')" )
    public List<CrFunderCntFeeRule> export(CrFunderCntFeeRule crFunderCntFeeRule) {
        return crFunderCntFeeRuleService.list(Wrappers.query(crFunderCntFeeRule));
    }
}
