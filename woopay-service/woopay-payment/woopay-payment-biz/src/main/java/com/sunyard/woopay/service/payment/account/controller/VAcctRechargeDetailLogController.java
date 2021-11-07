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

package com.sunyard.woopay.service.payment.account.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.account.entity.VAcctRechargeDetailLog;
import com.sunyard.woopay.service.payment.account.service.VAcctRechargeDetailLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 虚拟账务充值详情流水表
 *
 * @author daoq.c
 * @date 2021-05-07 15:14:13
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vacctrechargedetaillog" )
@Api(value = "vacctrechargedetaillog", tags = "虚拟账务充值详情流水表管理")
public class VAcctRechargeDetailLogController {

    private final VAcctRechargeDetailLogService vAcctRechargeDetailLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vAcctRechargeDetailLog 虚拟账务充值详情流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
//    @PreAuthorize("@pms.hasPermission('generator_vacctrechargedetaillog_view')" )
    public R getVAcctRechargeDetailLogPage(Page page, VAcctRechargeDetailLog vAcctRechargeDetailLog) {
        return R.ok(vAcctRechargeDetailLogService.page(page, Wrappers.query(vAcctRechargeDetailLog)));
    }


    /**
     * 通过id查询虚拟账务充值详情流水表
     * @param acctRechargeId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{acctRechargeId}" )
    @PreAuthorize("@pms.hasPermission('generator_vacctrechargedetaillog_view')" )
    public R getById(@PathVariable("acctRechargeId" ) String acctRechargeId) {
        return R.ok(vAcctRechargeDetailLogService.getById(acctRechargeId));
    }

    /**
     * 新增虚拟账务充值详情流水表
     * @param vAcctRechargeDetailLog 虚拟账务充值详情流水表
     * @return R
     */
    @ApiOperation(value = "新增虚拟账务充值详情流水表", notes = "新增虚拟账务充值详情流水表")
    @SysLog("新增虚拟账务充值详情流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_vacctrechargedetaillog_add')" )
    public R save(@RequestBody VAcctRechargeDetailLog vAcctRechargeDetailLog) {
        return R.ok(vAcctRechargeDetailLogService.save(vAcctRechargeDetailLog));
    }

    /**
     * 修改虚拟账务充值详情流水表
     * @param vAcctRechargeDetailLog 虚拟账务充值详情流水表
     * @return R
     */
    @ApiOperation(value = "修改虚拟账务充值详情流水表", notes = "修改虚拟账务充值详情流水表")
    @SysLog("修改虚拟账务充值详情流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_vacctrechargedetaillog_edit')" )
    public R updateById(@RequestBody VAcctRechargeDetailLog vAcctRechargeDetailLog) {
        return R.ok(vAcctRechargeDetailLogService.updateById(vAcctRechargeDetailLog));
    }

    /**
     * 通过id删除虚拟账务充值详情流水表
     * @param acctRechargeId id
     * @return R
     */
    @ApiOperation(value = "通过id删除虚拟账务充值详情流水表", notes = "通过id删除虚拟账务充值详情流水表")
    @SysLog("通过id删除虚拟账务充值详情流水表" )
    @DeleteMapping("/{acctRechargeId}" )
    @PreAuthorize("@pms.hasPermission('generator_vacctrechargedetaillog_del')" )
    public R removeById(@PathVariable String acctRechargeId) {
        return R.ok(vAcctRechargeDetailLogService.removeById(acctRechargeId));
    }

    /**
     * 通过充值流水表id查询虚拟账务充值详情流水表
     * @param acctRechargeId acctConsumeId
     * @return R
     */
    @ApiOperation(value = "通过acctConsumeId查询", notes = "通过acctConsumeId查询")
    @GetMapping("/getByChargeId/{acct_recharge_id}" )
    public R getByChargeId(@PathVariable("acct_recharge_id" ) String acctRechargeId) {
        QueryWrapper queryWrapper=new QueryWrapper();
        queryWrapper.eq("acct_recharge_id",acctRechargeId);
        return R.ok(vAcctRechargeDetailLogService.getOne(queryWrapper));
    }

}
