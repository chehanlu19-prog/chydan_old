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

package com.sunyard.woopay.service.core.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.data.entity.CalcCostRule;
import com.sunyard.woopay.service.core.dto.resp.CalcCostRuleRespDto;
import com.sunyard.woopay.service.core.service.CalcCostRuleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 计费规则信息表
 *
 * @author pigx code generator
 * @date 2021-12-05 18:10:14
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/calccostrule" )
@Api(value = "calccostrule", tags = "计费规则信息表管理")
public class CalcCostRuleController {

    private final CalcCostRuleService calcCostRuleService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param calcCostRule 计费规则信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('data_calccostrule_view')" )
    public R getCalcCostRulePage(Page page, CalcCostRule calcCostRule) {
		calcCostRule.setDeletedFlag("0");
        return R.ok(calcCostRuleService.page(page, Wrappers.query(calcCostRule)));
    }


    /**
     * 通过id查询计费规则信息表
     * @param ruleId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{ruleId}" )
    @PreAuthorize("@pms.hasPermission('data_calccostrule_view')" )
    public R getById(@PathVariable("ruleId" ) String ruleId) {
        return R.ok(calcCostRuleService.getById(ruleId));
    }

    /**
     * 新增计费规则信息表
     * @param calcCostRule 计费规则信息表
     * @return R
     */
    @ApiOperation(value = "新增计费规则信息表", notes = "新增计费规则信息表")
    @SysLog("新增计费规则信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('data_calccostrule_add')" )
    public R save(@RequestBody CalcCostRule calcCostRule) {
        return calcCostRuleService.saveRule(calcCostRule);
    }

    /**
     * 修改计费规则信息表
     * @param calcCostRule 计费规则信息表
     * @return R
     */
    @ApiOperation(value = "修改计费规则信息表", notes = "修改计费规则信息表")
    @SysLog("修改计费规则信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('data_calccostrule_edit')" )
    public R updateById(@RequestBody CalcCostRule calcCostRule) {
        return R.ok(calcCostRuleService.updateRule(calcCostRule));
    }

    /**
     * 通过id删除计费规则信息表
     * @param ruleId id
     * @return R
     */
    @ApiOperation(value = "通过id删除计费规则信息表", notes = "通过id删除计费规则信息表")
    @SysLog("通过id删除计费规则信息表" )
    @DeleteMapping("/{ruleId}" )
    @PreAuthorize("@pms.hasPermission('data_calccostrule_del')" )
    public R removeById(@PathVariable String ruleId) {
        return R.ok(calcCostRuleService.deleteRule(ruleId));
    }


    /**
     * 导出excel 表格
     * @param calcCostRule 查询条件
     * @return excel 文件流
     */
    //@Inner(value = false)
    @ResponseExcel(name = "calcCostRule")
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('data_calccostrule_export')" )
    public List<CalcCostRuleRespDto> export(CalcCostRule calcCostRule) {
        return calcCostRuleService.download();
    }

	@ApiOperation(value = "校验计费规则名称",notes = "校验计费规则名称")
	@PostMapping("/checkRuleName")
	public R checkRuleName(@RequestBody CalcCostRule calcCostRule) {
		return R.ok(calcCostRuleService.checkRuleName(calcCostRule));
	}
}
