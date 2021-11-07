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

package com.sunyard.woopay.service.recon.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.service.BoaEventService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 对账事件表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@RestController
@AllArgsConstructor
@RequestMapping("/boaevent" )
@Api(value = "boaevent", tags = "对账事件表管理")
public class BoaEventController {

    private final  BoaEventService boaEventService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param boaEvent 对账事件表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('boa_boaevent_view')" )
    public R getBoaEventPage(Page page, BoaEvent boaEvent) {
        return R.ok(boaEventService.page(page, Wrappers.query(boaEvent)));
    }


    /**
     * 通过id查询对账事件表
     * @param eventId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{eventId}" )
    @PreAuthorize("@pms.hasPermission('boa_boaevent_view')" )
    public R getById(@PathVariable("eventId" ) String eventId) {
        return R.ok(boaEventService.getById(eventId));
    }

    /**
     * 新增对账事件表
     * @param boaEvent 对账事件表
     * @return R
     */
    @ApiOperation(value = "新增对账事件表", notes = "新增对账事件表")
    @SysLog("新增对账事件表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('boa_boaevent_add')" )
    public R save(@RequestBody BoaEvent boaEvent) {
        return R.ok(boaEventService.save(boaEvent));
    }

    /**
     * 修改对账事件表
     * @param boaEvent 对账事件表
     * @return R
     */
    @ApiOperation(value = "修改对账事件表", notes = "修改对账事件表")
    @SysLog("修改对账事件表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('boa_boaevent_edit')" )
    public R updateById(@RequestBody BoaEvent boaEvent) {
        return R.ok(boaEventService.updateById(boaEvent));
    }

    /**
     * 通过id删除对账事件表
     * @param eventId id
     * @return R
     */
    @ApiOperation(value = "通过id删除对账事件表", notes = "通过id删除对账事件表")
    @SysLog("通过id删除对账事件表" )
    @DeleteMapping("/{eventId}" )
    @PreAuthorize("@pms.hasPermission('boa_boaevent_del')" )
    public R removeById(@PathVariable String eventId) {
        return R.ok(boaEventService.removeById(eventId));
    }

    /**
     * 对账事件下拉框
     */
//    @ApiOperation(value = "查询系统编号", notes = "查询系统编号")
    @GetMapping("/getBoaEventName" )
//    @PreAuthorize("@pms.hasPermission('base_bizsysinfo_view')" )
    public R getBoaEventName() {
        QueryWrapper queryWrapper = new QueryWrapper();
        return R.ok(boaEventService.list(queryWrapper));
    }

}
