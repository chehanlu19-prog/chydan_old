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

package com.sunyard.woopay.service.account.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.data.entity.AcctLogProcess;
import com.sunyard.woopay.service.account.service.AcctLogProcessService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 账户开通流程表
 *
 * @author daoq.c
 * @date 2021-11-24 20:40:42
 */
@RestController
@AllArgsConstructor
@RequestMapping("/acctlogprocess" )
@Api(value = "acctlogprocess", tags = "账户开通流程表管理")
public class AcctLogProcessController {

    private final AcctLogProcessService acctLogProcessService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param acctLogProcess 账户开通流程表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('data_acctlogprocess_view')" )
    public R getAcctLogProcessPage(Page page, AcctLogProcess acctLogProcess) {
        return R.ok(acctLogProcessService.page(page, Wrappers.query(acctLogProcess)));
    }


    /**
     * 通过id查询账户开通流程表
     * @param processId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{processId}" )
    @PreAuthorize("@pms.hasPermission('data_acctlogprocess_view')" )
    public R getById(@PathVariable("processId" ) String processId) {
        return R.ok(acctLogProcessService.getById(processId));
    }

    /**
     * 新增账户开通流程表
     * @param acctLogProcess 账户开通流程表
     * @return R
     */
    @ApiOperation(value = "新增账户开通流程表", notes = "新增账户开通流程表")
    @SysLog("新增账户开通流程表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('data_acctlogprocess_add')" )
    public R save(@RequestBody AcctLogProcess acctLogProcess) {
        return R.ok(acctLogProcessService.save(acctLogProcess));
    }

    /**
     * 修改账户开通流程表
     * @param acctLogProcess 账户开通流程表
     * @return R
     */
    @ApiOperation(value = "修改账户开通流程表", notes = "修改账户开通流程表")
    @SysLog("修改账户开通流程表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('data_acctlogprocess_edit')" )
    public R updateById(@RequestBody AcctLogProcess acctLogProcess) {
        return R.ok(acctLogProcessService.updateById(acctLogProcess));
    }

    /**
     * 通过id删除账户开通流程表
     * @param processId id
     * @return R
     */
    @ApiOperation(value = "通过id删除账户开通流程表", notes = "通过id删除账户开通流程表")
    @SysLog("通过id删除账户开通流程表" )
    @DeleteMapping("/{processId}" )
    @PreAuthorize("@pms.hasPermission('data_acctlogprocess_del')" )
    public R removeById(@PathVariable String processId) {
        return R.ok(acctLogProcessService.removeById(processId));
    }

}
