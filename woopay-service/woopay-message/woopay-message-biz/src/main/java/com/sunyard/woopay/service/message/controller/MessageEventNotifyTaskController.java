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
import com.sunyard.woopay.service.message.entity.MessageEventNotifyTask;
import com.sunyard.woopay.service.message.service.MessageEventNotifyTaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 消息事件通知任务
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:47
 */
@RestController
@AllArgsConstructor
@RequestMapping("/messageeventnotifytask" )
@Api(value = "messageeventnotifytask", tags = "消息事件通知任务管理")
public class MessageEventNotifyTaskController {

    private final  MessageEventNotifyTaskService messageEventNotifyTaskService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param messageEventNotifyTask 消息事件通知任务
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('notify_messageeventnotifytask_view')" )
    public R getMessageEventNotifyTaskPage(Page page, MessageEventNotifyTask messageEventNotifyTask) {
        return R.ok(messageEventNotifyTaskService.page(page, Wrappers.query(messageEventNotifyTask)));
    }


    /**
     * 通过id查询消息事件通知任务
     * @param taskId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{taskId}" )
    @PreAuthorize("@pms.hasPermission('notify_messageeventnotifytask_view')" )
    public R getById(@PathVariable("taskId" ) String taskId) {
        return R.ok(messageEventNotifyTaskService.getById(taskId));
    }

    /**
     * 新增消息事件通知任务
     * @param messageEventNotifyTask 消息事件通知任务
     * @return R
     */
    @ApiOperation(value = "新增消息事件通知任务", notes = "新增消息事件通知任务")
    @SysLog("新增消息事件通知任务" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('notify_messageeventnotifytask_add')" )
    public R save(@RequestBody MessageEventNotifyTask messageEventNotifyTask) {
        return R.ok(messageEventNotifyTaskService.save(messageEventNotifyTask));
    }

    /**
     * 修改消息事件通知任务
     * @param messageEventNotifyTask 消息事件通知任务
     * @return R
     */
    @ApiOperation(value = "修改消息事件通知任务", notes = "修改消息事件通知任务")
    @SysLog("修改消息事件通知任务" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('notify_messageeventnotifytask_edit')" )
    public R updateById(@RequestBody MessageEventNotifyTask messageEventNotifyTask) {
        return R.ok(messageEventNotifyTaskService.updateById(messageEventNotifyTask));
    }

    /**
     * 通过id删除消息事件通知任务
     * @param taskId id
     * @return R
     */
    @ApiOperation(value = "通过id删除消息事件通知任务", notes = "通过id删除消息事件通知任务")
    @SysLog("通过id删除消息事件通知任务" )
    @DeleteMapping("/{taskId}" )
    @PreAuthorize("@pms.hasPermission('notify_messageeventnotifytask_del')" )
    public R removeById(@PathVariable String taskId) {
        return R.ok(messageEventNotifyTaskService.removeById(taskId));
    }

}
