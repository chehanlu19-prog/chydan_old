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

package com.sunyard.woopay.service.calc.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.calc.entity.MajorEventLog;
import com.sunyard.woopay.service.calc.service.MajorEventLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 重要事件记录表
 *
 * @author wd
 * @date 2021-07-19 20:20:28
 */
@RestController
@AllArgsConstructor
@RequestMapping("/majoreventlog" )
@Api(value = "majoreventlog", tags = "重要事件记录表管理")
public class MajorEventLogController {

    private final  MajorEventLogService majorEventLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param majorEventLog 重要事件记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('service.txn.base_majoreventlog_view')" )
    public R getMajorEventLogPage(Page page, MajorEventLog majorEventLog) {
        return R.ok(majorEventLogService.page(page, Wrappers.query(majorEventLog)));
    }


    /**
     * 通过id查询重要事件记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('service.txn.base_majoreventlog_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(majorEventLogService.getById(id));
    }

    /**
     * 新增重要事件记录表
     * @param majorEventLog 重要事件记录表
     * @return R
     */
    @ApiOperation(value = "新增重要事件记录表", notes = "新增重要事件记录表")
    @SysLog("新增重要事件记录表" )
    @PostMapping
	@Inner(value = false)
//    @PreAuthorize("@pms.hasPermission('service.txn.base_majoreventlog_add')" )
    public R save(@RequestBody MajorEventLog majorEventLog) {
        return R.ok(majorEventLogService.save(majorEventLog));
    }

    /**
     * 修改重要事件记录表
     * @param majorEventLog 重要事件记录表
     * @return R
     */
    @ApiOperation(value = "修改重要事件记录表", notes = "修改重要事件记录表")
    @SysLog("修改重要事件记录表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('service.txn.base_majoreventlog_edit')" )
    public R updateById(@RequestBody MajorEventLog majorEventLog) {
        return R.ok(majorEventLogService.updateById(majorEventLog));
    }

    /**
     * 通过id删除重要事件记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除重要事件记录表", notes = "通过id删除重要事件记录表")
    @SysLog("通过id删除重要事件记录表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('service.txn.base_majoreventlog_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(majorEventLogService.removeById(id));
    }

}
