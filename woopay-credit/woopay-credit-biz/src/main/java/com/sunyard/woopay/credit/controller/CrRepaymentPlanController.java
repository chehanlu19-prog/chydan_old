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
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.CrRepaymentPlanReqDto;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 还款计划表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:21
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/crrepaymentplan" )
@Api(value = "crrepaymentplan", tags = "还款计划表管理")
public class CrRepaymentPlanController {

    private final  CrRepaymentPlanService crRepaymentPlanService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('credit_crrepaymentplan_view')" )
    public R getCrRepaymentPlanPage(Page page, CrRepaymentPlanReqDto crRepaymentPlanReqDto) {
		return R.ok(crRepaymentPlanService.queryPage(page, crRepaymentPlanReqDto));
    }


    /**
     * 通过id查询还款计划表
     * @param repayPlanId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{repayPlanId}" )
    @PreAuthorize("@pms.hasPermission('credit_crrepaymentplan_view')" )
    public R getById(@PathVariable("repayPlanId" ) String repayPlanId) {
        return R.ok(crRepaymentPlanService.getById(repayPlanId));
    }

    /**
     * 新增还款计划表
     * @param crRepaymentPlan 还款计划表
     * @return R
     */
    @ApiOperation(value = "新增还款计划表", notes = "新增还款计划表")
    @SysLog("新增还款计划表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('credit_crrepaymentplan_add')" )
    public R save(@RequestBody CrRepaymentPlan crRepaymentPlan) {
		boolean info = crRepaymentPlanService.save(crRepaymentPlan);
		if (info) {
			return R.ok(null,"添加信息成功");
		}else {
			return R.failed("添加失败");
		}
    }

    /**
     * 修改还款计划表
     * @param crRepaymentPlan 还款计划表
     * @return R
     */
    @ApiOperation(value = "修改还款计划表", notes = "修改还款计划表")
    @SysLog("修改还款计划表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('credit_crrepaymentplan_edit')" )
    public R updateById(@RequestBody CrRepaymentPlan crRepaymentPlan) {
		boolean info = crRepaymentPlanService.updateById(crRepaymentPlan);
		if (info) {
			return R.ok(null,"修改信息成功");
		}else {
			return R.failed("修改失败");
		}
    }

    /**
     * 通过id删除还款计划表
     * @param repayPlanId id
     * @return R
     */
    @ApiOperation(value = "通过id删除还款计划表", notes = "通过id删除还款计划表")
    @SysLog("通过id删除还款计划表" )
    @DeleteMapping("/{repayPlanId}" )
    @PreAuthorize("@pms.hasPermission('credit_crrepaymentplan_del')" )
    public R removeById(@PathVariable String repayPlanId) {
		boolean info = crRepaymentPlanService.removeById(repayPlanId);
		if (info) {
			return R.ok(null,"删除信息成功");
		}else {
			return R.failed("删除失败");
		}
    }

    @Inner(value = false)
	@PostMapping("/update/depositStatusbyId")
	public R updDepositStatusById(List id){

    	log.info("根据id：{}更新收买撤销状态",id);
    	return crRepaymentPlanService.updDepositStatusById(id);
	}

}
