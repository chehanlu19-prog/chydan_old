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
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.CrFunderCntFeeRuleDto;
import com.sunyard.woopay.credit.entity.CrFunderCntFeeRule;
import com.sunyard.woopay.credit.manager.FunderCntFeeRuleManager;
import com.sunyard.woopay.credit.service.CrFunderCntFeeRuleService;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
	private FunderCntFeeRuleManager funderCntFeeRuleManager;

    /**
     * 分页查询

     * @return
     */
    //@Inner(value = false)
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @PostMapping("/page" )
    @PreAuthorize("@pms.hasPermission('credit_fundercntfeerule_view')" )
    public Rresult getCrFunderCntFeeRulePage(  @RequestBody CrFunderCntFeeRuleDto crFunderCntFeeRule) {
        return Rresult.ok(
        		crFunderCntFeeRuleService.pageList(new Page(crFunderCntFeeRule.getCurrent(),crFunderCntFeeRule.getSize()), crFunderCntFeeRule));
    }




    /**
     * 新增资方计费规则
     * @param crFunderCntFeeRule 资方计费规则
     * @return R
     */
    @ApiOperation(value = "新增资方计费规则", notes = "新增资方计费规则")
    @SysLog("新增资方计费规则" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('credit_fundercntfeerule_add')" )
    public Rresult save(@RequestBody CrFunderCntFeeRule crFunderCntFeeRule) {
        return funderCntFeeRuleManager.addCntFeeRule(crFunderCntFeeRule);
    }

    /**
     * 修改资方计费规则
     * @param crFunderCntFeeRule 资方计费规则
     * @return R
     */
    @ApiOperation(value = "修改资方计费规则", notes = "修改资方计费规则")
    @SysLog("修改资方计费规则" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('credit_fundercntfeerule_edit')" )
    public Rresult updateById(@RequestBody CrFunderCntFeeRule crFunderCntFeeRule) {
        return crFunderCntFeeRuleService.updateRule(crFunderCntFeeRule);
    }

    /**
     * 通过id删除资方计费规则
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除资方计费规则", notes = "通过id删除资方计费规则")
    @SysLog("通过id删除资方计费规则" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('credit_fundercntfeerule_del')" )
    public Rresult removeById(@PathVariable Long id) {
        return crFunderCntFeeRuleService.loginDel(id);
    }


}
