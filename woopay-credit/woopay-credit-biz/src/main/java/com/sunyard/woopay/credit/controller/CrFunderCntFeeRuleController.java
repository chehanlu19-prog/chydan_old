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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.CrFunderCntFeeRuleDto;
import com.sunyard.woopay.credit.entity.CrFunderCntFeeRule;
import com.sunyard.woopay.credit.manager.FunderCntFeeRuleManager;
import com.sunyard.woopay.credit.service.CrFunderCntFeeRuleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 资方计费规则
 *
 * @author pigx code generator
 * @date 2022-05-19 14:43:45
 */
@Slf4j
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
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @PostMapping("/page" )
	@PreAuthorize("@pms.hasPermission('credit_fundercntfeerule_view')" )
    public Rresult getCrFunderCntFeeRulePage(  @RequestBody CrFunderCntFeeRuleDto crFunderCntFeeRule) {
    	log.info("资方计费规则分页查询入参:{}",crFunderCntFeeRule);
        return Rresult.ok(
        		crFunderCntFeeRuleService.pageList(new Page(crFunderCntFeeRule.getCurrent(),crFunderCntFeeRule.getSize()), crFunderCntFeeRule));
    }




    /**
     * 新增资方计费规则
     * @param crFunderCntFeeRule 资方计费规则
     * @return R
     */
    @ApiOperation(value = "新增资方计费规则", notes = "新增资方计费规则")
    @PostMapping("/add")
	@PreAuthorize("@pms.hasPermission('credit_fundercntfeerule_add')" )
    public Rresult save(@RequestBody CrFunderCntFeeRule crFunderCntFeeRule) {
		log.info("新增资方计费规则入参:{}",crFunderCntFeeRule);
        return funderCntFeeRuleManager.addCntFeeRule(crFunderCntFeeRule);
    }

    /**
     * 修改资方计费规则
     * @param crFunderCntFeeRule 资方计费规则
     * @return R
     */
    @ApiOperation(value = "修改资方计费规则", notes = "修改资方计费规则")
    @PutMapping
	@PreAuthorize("@pms.hasPermission('credit_fundercntfeerule_edit')" )
    public Rresult updateById(@RequestBody CrFunderCntFeeRule crFunderCntFeeRule) {
		log.info("修改资方计费规则入参:{}",crFunderCntFeeRule);
        return crFunderCntFeeRuleService.updateRule(crFunderCntFeeRule);
    }

    /**
     * 通过id删除资方计费规则
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除资方计费规则", notes = "通过id删除资方计费规则")
    @DeleteMapping("/{id}" )
	@PreAuthorize("@pms.hasPermission('credit_fundercntfeerule_del')" )
    public Rresult removeById(@PathVariable Long id) {
        log.info("通过id逻辑删除资方计费规则,id:{}",id);
    	return crFunderCntFeeRuleService.loginDel(id);
    }


}
