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

package com.sunyard.woopay.service.payment.controller;

import cn.hutool.core.util.ArrayUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.dto.BizMajorEventLogDto;
import com.sunyard.woopay.service.payment.entity.BizMajorEventLog;
import com.sunyard.woopay.service.payment.service.BizMajorEventLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 重要事件日志表
 *
 * @author pigx code generator
 * @date 2020-12-29 09:23:24
 */
@RestController
@AllArgsConstructor
@RequestMapping("/bizmajoreventlog" )
@Api(value = "bizmajoreventlog", tags = "重要事件日志表管理")
public class BizMajorEventLogController {

    private final BizMajorEventLogService bizMajorEventLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param bizMajorEventLog 重要事件日志表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_bizmajoreventlog_view')" )
    public R getBizMajorEventLogPage(Page page, BizMajorEventLogDto bizMajorEventLog) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq(bizMajorEventLog.getType()!=null,"type",bizMajorEventLog.getType())
                .like(bizMajorEventLog.getTitle()!=null,"title",bizMajorEventLog.getTitle())
                .eq(bizMajorEventLog.getServiceId()!=null,"service_id",bizMajorEventLog.getServiceId()).orderByDesc("id");
        if(ArrayUtil.isNotEmpty(bizMajorEventLog.getCrtTime())){
            queryWrapper.between("crt_time",bizMajorEventLog.getCrtTime()[0],bizMajorEventLog.getCrtTime()[1]);

        }
        return R.ok(bizMajorEventLogService.page(page, queryWrapper));
    }


    /**
     * 通过id查询重要事件日志表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizmajoreventlog_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(bizMajorEventLogService.getById(id));
    }

    /**
     * 新增重要事件日志表
     * @param bizMajorEventLog 重要事件日志表
     * @return R
     */
    @ApiOperation(value = "新增重要事件日志表", notes = "新增重要事件日志表")
    @SysLog("新增重要事件日志表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_bizmajoreventlog_add')" )
    public R save(@RequestBody BizMajorEventLog bizMajorEventLog) {
        return R.ok(bizMajorEventLogService.save(bizMajorEventLog));
    }

    /**
     * 修改重要事件日志表
     * @param bizMajorEventLog 重要事件日志表
     * @return R
     */
    @ApiOperation(value = "修改重要事件日志表", notes = "修改重要事件日志表")
    @SysLog("修改重要事件日志表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_bizmajoreventlog_edit')" )
    public R updateById(@RequestBody BizMajorEventLog bizMajorEventLog) {
        return R.ok(bizMajorEventLogService.updateById(bizMajorEventLog));
    }

    /**
     * 通过id删除重要事件日志表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除重要事件日志表", notes = "通过id删除重要事件日志表")
    @SysLog("通过id删除重要事件日志表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizmajoreventlog_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(bizMajorEventLogService.removeById(id));
    }

}
