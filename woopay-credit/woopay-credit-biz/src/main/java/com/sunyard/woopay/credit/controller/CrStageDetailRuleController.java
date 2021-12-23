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
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.credit.entity.CrStageDetailRule;
import com.sunyard.woopay.credit.service.CrStageDetailRuleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;


/**
 * 分期规则明细表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/crstagedetailrule" )
@Api(value = "crstagedetailrule", tags = "分期规则明细表管理")
public class CrStageDetailRuleController {

    private final  CrStageDetailRuleService crStageDetailRuleService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param crStageDetailRule 分期规则明细表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('credit_crstagedetailrule_view')" )
    public R getCrStageDetailRulePage(Page page, CrStageDetailRule crStageDetailRule) {
		crStageDetailRule.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
        return R.ok(crStageDetailRuleService.page(page, Wrappers.query(crStageDetailRule)));
    }


    /**
     * 通过id查询分期规则明细表
     * @param ruleDetailId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{ruleDetailId}" )
    @PreAuthorize("@pms.hasPermission('credit_crstagedetailrule_view')" )
    public R getById(@PathVariable("ruleDetailId" ) String ruleDetailId) {
        return R.ok(crStageDetailRuleService.getById(ruleDetailId));
    }

    /**
     * 新增分期规则明细表
     * @param crStageDetailRule 分期规则明细表
     * @return R
     */
    @ApiOperation(value = "新增分期规则明细表", notes = "新增分期规则明细表")
    @SysLog("新增分期规则明细表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('credit_crstagedetailrule_add')" )
    public R save(@RequestBody CrStageDetailRule crStageDetailRule) {
		ParamValidateUtils.validate(crStageDetailRule);
		boolean info = crStageDetailRuleService.saveRule(crStageDetailRule);
		if (info) {
			return R.ok(null,"新增信息成功");
		}else {
			return R.failed("新增失败");
		}
    }

    /**
     * 修改分期规则明细表
     * @param crStageDetailRule 分期规则明细表
     * @return R
     */
    @ApiOperation(value = "修改分期规则明细表", notes = "修改分期规则明细表")
    @SysLog("修改分期规则明细表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('credit_crstagedetailrule_edit')" )
    public R updateById(@RequestBody CrStageDetailRule crStageDetailRule) {
		ParamValidateUtils.validate(crStageDetailRule);
		crStageDetailRule.setUpdatedTime(LocalDateTime.now());
		boolean info = crStageDetailRuleService.updateById(crStageDetailRule);
		if (info) {
			return R.ok(null,"修改信息成功");
		}else {
			return R.failed("修改失败");
		}
    }

    /**
     * 通过id删除分期规则明细表
     * @param ruleDetailId id
     * @return R
     */
    @ApiOperation(value = "通过id删除分期规则明细表", notes = "通过id删除分期规则明细表")
    @SysLog("通过id删除分期规则明细表" )
    @DeleteMapping("/{ruleDetailId}" )
    @PreAuthorize("@pms.hasPermission('credit_crstagedetailrule_del')" )
    public R removeById(@PathVariable String ruleDetailId) {
		CrStageDetailRule crStageDetailRule = new CrStageDetailRule();
		crStageDetailRule.setRuleDetailId(ruleDetailId);
		crStageDetailRule.setDeletedFlag(DeletedFlagEnum.DELETED.getCode());
		boolean info = crStageDetailRuleService.updateById(crStageDetailRule);
		if (info) {
			return R.ok(null,"删除信息成功");
		}else {
			return R.failed("删除失败");
		}
    }

	/**
	 * 获取规则明细下拉列表数据
	 * @return R
	 */
	@SysLog("获取规则明细下拉列表数据")
	@GetMapping("/all/selectDic")
	public R selectDicAll() {
		return R.ok(crStageDetailRuleService.selectDicAll());
	}

}
