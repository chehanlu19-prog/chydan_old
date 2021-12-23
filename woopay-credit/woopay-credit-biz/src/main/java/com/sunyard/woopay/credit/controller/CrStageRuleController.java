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
import com.sunyard.woopay.credit.entity.CrStageRule;
import com.sunyard.woopay.credit.service.CrStageRuleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;


/**
 * 分期规则表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:13
 */
@RestController
@AllArgsConstructor
@RequestMapping("/crstagerule" )
@Api(value = "crstagerule", tags = "分期规则表管理")
public class CrStageRuleController {

    private final  CrStageRuleService crStageRuleService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param crStageRule 分期规则表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('credit_crstagerule_view')" )
    public R getCrStageRulePage(Page page, CrStageRule crStageRule) {
		crStageRule.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
        return R.ok(crStageRuleService.page(page, Wrappers.query(crStageRule)));
    }


    /**
     * 通过id查询分期规则表
     * @param ruleId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{ruleId}" )
    @PreAuthorize("@pms.hasPermission('credit_crstagerule_view')" )
    public R getById(@PathVariable("ruleId" ) String ruleId) {
        return R.ok(crStageRuleService.getById(ruleId));
    }

    /**
     * 新增分期规则表
     * @param crStageRule 分期规则表
     * @return R
     */
    @ApiOperation(value = "新增分期规则表", notes = "新增分期规则表")
    @SysLog("新增分期规则表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('credit_crstagerule_add')" )
    public R save(@RequestBody CrStageRule crStageRule) {
		ParamValidateUtils.validate(crStageRule);
		return crStageRuleService.saveRule(crStageRule);
    }


    /**
     * 修改分期规则表
     * @param crStageRule 分期规则表
     * @return R
     */
    @ApiOperation(value = "修改分期规则表", notes = "修改分期规则表")
    @SysLog("修改分期规则表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('credit_crstagerule_edit')" )
    public R updateById(@RequestBody CrStageRule crStageRule) {
		ParamValidateUtils.validate(crStageRule);
		crStageRule.setUpdatedTime(LocalDateTime.now());
		boolean info = crStageRuleService.updateById(crStageRule);
		if (info) {
			return R.ok(null,"修改信息成功");
		}else {
			return R.failed("修改失败");
		}
    }

    /**
     * 通过id删除分期规则表
     * @param ruleId id
     * @return R
     */
    @ApiOperation(value = "通过id删除分期规则表", notes = "通过id删除分期规则表")
    @SysLog("通过id删除分期规则表" )
    @DeleteMapping("/{ruleId}" )
    @PreAuthorize("@pms.hasPermission('credit_crstagerule_del')" )
    public R removeById(@PathVariable String ruleId) {
		CrStageRule crStageRule = new CrStageRule();
		crStageRule.setRuleId(ruleId);
		crStageRule.setDeletedFlag(DeletedFlagEnum.DELETED.getCode());
		boolean info = crStageRuleService.updateById(crStageRule);
		if (info) {
			return R.ok(null,"删除信息成功");
		}else {
			return R.failed("删除失败");
		}
    }

}
