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
import com.sunyard.woopay.service.payment.account.entity.VAcctConsumeDetailLog;
import com.sunyard.woopay.service.payment.account.service.VAcctConsumeDetailLogService;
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
@RequestMapping("/vacctconsumedetaillog" )
@Api(value = "vacctconsumedetaillog", tags = "虚拟账务充值详情流水表管理")
public class VAcctConsumeDetailLogController {

    private final VAcctConsumeDetailLogService vAcctConsumeDetailLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vAcctConsumeDetailLog 虚拟账务充值详情流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
//    @PreAuthorize("@pms.hasPermission('generator_vacctconsumedetaillog_view')" )
    public R getVAcctConsumeDetailLogPage(Page page, VAcctConsumeDetailLog vAcctConsumeDetailLog) {
        return R.ok(vAcctConsumeDetailLogService.page(page, Wrappers.query(vAcctConsumeDetailLog)));
    }


    /**
     * 通过id查询虚拟账务充值详情流水表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_vacctconsumedetaillog_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(vAcctConsumeDetailLogService.getById(id));
    }

    /**
     * 新增虚拟账务充值详情流水表
     * @param vAcctConsumeDetailLog 虚拟账务充值详情流水表
     * @return R
     */
    @ApiOperation(value = "新增虚拟账务充值详情流水表", notes = "新增虚拟账务充值详情流水表")
    @SysLog("新增虚拟账务充值详情流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_vacctconsumedetaillog_add')" )
    public R save(@RequestBody VAcctConsumeDetailLog vAcctConsumeDetailLog) {
        return R.ok(vAcctConsumeDetailLogService.save(vAcctConsumeDetailLog));
    }

    /**
     * 修改虚拟账务充值详情流水表
     * @param vAcctConsumeDetailLog 虚拟账务充值详情流水表
     * @return R
     */
    @ApiOperation(value = "修改虚拟账务充值详情流水表", notes = "修改虚拟账务充值详情流水表")
    @SysLog("修改虚拟账务充值详情流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_vacctconsumedetaillog_edit')" )
    public R updateById(@RequestBody VAcctConsumeDetailLog vAcctConsumeDetailLog) {
        return R.ok(vAcctConsumeDetailLogService.updateById(vAcctConsumeDetailLog));
    }

    /**
     * 通过id删除虚拟账务充值详情流水表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除虚拟账务充值详情流水表", notes = "通过id删除虚拟账务充值详情流水表")
    @SysLog("通过id删除虚拟账务充值详情流水表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_vacctconsumedetaillog_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(vAcctConsumeDetailLogService.removeById(id));
    }

    /**
     * 通过充值流水表id查询虚拟账务充值详情流水表
     * @param acctConsumeId acctConsumeId
     * @return R
     */
    @ApiOperation(value = "通过acctConsumeId查询", notes = "通过acctConsumeId查询")
    @GetMapping("/getByConsumeId/{acct_consume_id}" )
    public R getByConsumeId(@PathVariable("acct_consume_id" ) String acctConsumeId) {
        QueryWrapper queryWrapper=new QueryWrapper();
        queryWrapper.eq("acct_consume_id",acctConsumeId);
        return R.ok(vAcctConsumeDetailLogService.getOne(queryWrapper));
    }

}
