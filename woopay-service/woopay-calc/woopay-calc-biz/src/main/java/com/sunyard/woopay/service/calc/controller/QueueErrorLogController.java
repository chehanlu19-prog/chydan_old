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
import com.sunyard.woopay.service.calc.entity.QueueErrorLog;
import com.sunyard.woopay.service.calc.service.QueueErrorLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 队列异常消息记录表
 *
 * @author wd
 * @date 2021-07-23 15:47:34
 */
@RestController
@AllArgsConstructor
@RequestMapping("/queueerrorlog" )
@Api(value = "queueerrorlog", tags = "队列异常消息记录表管理")
public class QueueErrorLogController {

    private final  QueueErrorLogService queueErrorLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param queueErrorLog 队列异常消息记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('service.txn.base_queueerrorlog_view')" )
    public R getQueueErrorLogPage(Page page, QueueErrorLog queueErrorLog) {
        return R.ok(queueErrorLogService.page(page, Wrappers.query(queueErrorLog)));
    }


    /**
     * 通过id查询队列异常消息记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('service.txn.base_queueerrorlog_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(queueErrorLogService.getById(id));
    }

    /**
     * 新增队列异常消息记录表
     * @param queueErrorLog 队列异常消息记录表
     * @return R
     */
    @ApiOperation(value = "新增队列异常消息记录表", notes = "新增队列异常消息记录表")
    @SysLog("新增队列异常消息记录表" )
	@Inner(value = false)
    @PostMapping
    public R save(@RequestBody QueueErrorLog queueErrorLog) {
        return R.ok(queueErrorLogService.save(queueErrorLog));
    }

    /**
     * 修改队列异常消息记录表
     * @param queueErrorLog 队列异常消息记录表
     * @return R
     */
    @ApiOperation(value = "修改队列异常消息记录表", notes = "修改队列异常消息记录表")
    @SysLog("修改队列异常消息记录表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('service.txn.base_queueerrorlog_edit')" )
    public R updateById(@RequestBody QueueErrorLog queueErrorLog) {
        return R.ok(queueErrorLogService.updateById(queueErrorLog));
    }

    /**
     * 通过id删除队列异常消息记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除队列异常消息记录表", notes = "通过id删除队列异常消息记录表")
    @SysLog("通过id删除队列异常消息记录表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('service.txn.base_queueerrorlog_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(queueErrorLogService.removeById(id));
    }

}
