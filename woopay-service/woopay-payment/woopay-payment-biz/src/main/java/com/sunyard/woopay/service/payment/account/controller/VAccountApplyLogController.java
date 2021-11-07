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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.account.entity.VAccountApplyLog;
import com.sunyard.woopay.service.payment.account.service.VAccountApplyLogService;
import com.sunyard.woopay.service.payment.dto.VAccountApplyLogDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 账户进件申请流水表
 *
 * @author pigx code generator
 * @date 2021-03-24 10:24:25
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vaccountapplylog" )
@Api(value = "vaccountapplylog", tags = "账户进件申请流水表管理")
public class VAccountApplyLogController {

    private final VAccountApplyLogService vAccountApplyLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vAccountApplyLogDto 账户进件申请流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('account_vaccountapplylog_view')" )
    public R getVAccountApplyLogPage(Page page, VAccountApplyLogDto vAccountApplyLogDto) {
        return R.ok(vAccountApplyLogService.pageList(page, vAccountApplyLogDto));
    }


    /**
     * 通过id查询账户进件申请流水表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('account_vaccountapplylog_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(vAccountApplyLogService.getById(id));
    }

    /**
     * 新增账户进件申请流水表
     * @param vAccountApplyLog 账户进件申请流水表
     * @return R
     */
    @ApiOperation(value = "新增账户进件申请流水表", notes = "新增账户进件申请流水表")
    @SysLog("新增账户进件申请流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('account_vaccountapplylog_add')" )
    public R save(@RequestBody VAccountApplyLog vAccountApplyLog) {
        return R.ok(vAccountApplyLogService.save(vAccountApplyLog));
    }

    /**
     * 修改账户进件申请流水表
     * @param vAccountApplyLog 账户进件申请流水表
     * @return R
     */
    @ApiOperation(value = "修改账户进件申请流水表", notes = "修改账户进件申请流水表")
    @SysLog("修改账户进件申请流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('account_vaccountapplylog_edit')" )
    public R updateById(@RequestBody VAccountApplyLog vAccountApplyLog) {
        return R.ok(vAccountApplyLogService.updateById(vAccountApplyLog));
    }

    /**
     * 通过id删除账户进件申请流水表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除账户进件申请流水表", notes = "通过id删除账户进件申请流水表")
    @SysLog("通过id删除账户进件申请流水表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('account_vaccountapplylog_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(vAccountApplyLogService.removeById(id));
    }

}
