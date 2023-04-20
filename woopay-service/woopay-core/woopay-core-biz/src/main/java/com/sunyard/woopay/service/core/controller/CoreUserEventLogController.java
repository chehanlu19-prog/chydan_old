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
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.dto.req.RepayRemindPopupDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.CoreUserEventLog;
import com.sunyard.woopay.service.core.service.CoreUserEventLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户事件表
 *
 * @author pigx code generator
 * @date 2023-03-29 16:33:07
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/coreusereventlog" )
@Api(value = "coreusereventlog", tags = "用户事件表管理")
@Slf4j
public class CoreUserEventLogController {

    private final CoreUserEventLogService coreUserEventLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param coreUserEventLog 用户事件表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_coreusereventlog_view')" )
    public R getCoreUserEventLogPage(Page page, CoreUserEventLog coreUserEventLog) {
        return R.ok(coreUserEventLogService.page(page, Wrappers.query(coreUserEventLog)));
    }


    /**
     * 通过id查询用户事件表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_coreusereventlog_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(coreUserEventLogService.getById(id));
    }

    /**
     * 新增用户事件表
     * @param coreUserEventLog 用户事件表
     * @return R
     */
    @ApiOperation(value = "新增用户事件表", notes = "新增用户事件表")
    @SysLog("新增用户事件表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_coreusereventlog_add')" )
    public R save(@RequestBody CoreUserEventLog coreUserEventLog) {
        return R.ok(coreUserEventLogService.save(coreUserEventLog));
    }

    /**
     * 修改用户事件表
     * @param coreUserEventLog 用户事件表
     * @return R
     */
    @ApiOperation(value = "修改用户事件表", notes = "修改用户事件表")
    @SysLog("修改用户事件表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_coreusereventlog_edit')" )
    public R updateById(@RequestBody CoreUserEventLog coreUserEventLog) {
        return R.ok(coreUserEventLogService.updateById(coreUserEventLog));
    }

    /**
     * 通过id删除用户事件表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除用户事件表", notes = "通过id删除用户事件表")
    @SysLog("通过id删除用户事件表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_coreusereventlog_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(coreUserEventLogService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param coreUserEventLog 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_coreusereventlog_export')" )
    public List<CoreUserEventLog> export(CoreUserEventLog coreUserEventLog) {
        return coreUserEventLogService.list(Wrappers.query(coreUserEventLog));
    }

	@Inner(value = false)
	@PostMapping("/repay/remind/popup")
	public SingleResponse repayRemindPopup(@RequestBody RepayRemindPopupDto reqDto) {
		log.info("还款提醒弹窗入参{}",reqDto);
		return coreUserEventLogService.repayRemindPopup(reqDto);
	}
}
