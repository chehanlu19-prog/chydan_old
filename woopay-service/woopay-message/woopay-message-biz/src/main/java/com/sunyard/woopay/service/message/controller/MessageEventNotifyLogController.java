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

package com.sunyard.woopay.service.message.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.message.entity.MessageEventNotifyLog;
import com.sunyard.woopay.service.message.service.MessageEventNotifyLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 消息事件通知记录
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:48
 */
@RestController
@AllArgsConstructor
@RequestMapping("/messageeventnotifylog" )
@Api(value = "messageeventnotifylog", tags = "消息事件通知记录管理")
public class MessageEventNotifyLogController {

    private final  MessageEventNotifyLogService messageEventNotifyLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param messageEventNotifyLog 消息事件通知记录
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('notify_messageeventnotifylog_view')" )
    public R getMessageEventNotifyLogPage(Page page, MessageEventNotifyLog messageEventNotifyLog) {
        return R.ok(messageEventNotifyLogService.page(page, Wrappers.query(messageEventNotifyLog)));
    }


    /**
     * 通过id查询消息事件通知记录
     * @param logId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{logId}" )
    @PreAuthorize("@pms.hasPermission('notify_messageeventnotifylog_view')" )
    public R getById(@PathVariable("logId" ) String logId) {
        return R.ok(messageEventNotifyLogService.getById(logId));
    }

    /**
     * 新增消息事件通知记录
     * @param messageEventNotifyLog 消息事件通知记录
     * @return R
     */
    @ApiOperation(value = "新增消息事件通知记录", notes = "新增消息事件通知记录")
    @SysLog("新增消息事件通知记录" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('notify_messageeventnotifylog_add')" )
    public R save(@RequestBody MessageEventNotifyLog messageEventNotifyLog) {
        return R.ok(messageEventNotifyLogService.save(messageEventNotifyLog));
    }

    /**
     * 修改消息事件通知记录
     * @param messageEventNotifyLog 消息事件通知记录
     * @return R
     */
    @ApiOperation(value = "修改消息事件通知记录", notes = "修改消息事件通知记录")
    @SysLog("修改消息事件通知记录" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('notify_messageeventnotifylog_edit')" )
    public R updateById(@RequestBody MessageEventNotifyLog messageEventNotifyLog) {
        return R.ok(messageEventNotifyLogService.updateById(messageEventNotifyLog));
    }

    /**
     * 通过id删除消息事件通知记录
     * @param logId id
     * @return R
     */
    @ApiOperation(value = "通过id删除消息事件通知记录", notes = "通过id删除消息事件通知记录")
    @SysLog("通过id删除消息事件通知记录" )
    @DeleteMapping("/{logId}" )
    @PreAuthorize("@pms.hasPermission('notify_messageeventnotifylog_del')" )
    public R removeById(@PathVariable String logId) {
        return R.ok(messageEventNotifyLogService.removeById(logId));
    }

}
