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
import com.sunyard.woopay.service.message.entity.MessageEvent;
import com.sunyard.woopay.service.message.service.MessageEventService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 消息事件
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:48
 */
@RestController
@AllArgsConstructor
@RequestMapping("/messageevent" )
@Api(value = "messageevent", tags = "消息事件管理")
public class MessageEventController {

    private final  MessageEventService messageEventService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param messageEvent 消息事件
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('notify_messageevent_view')" )
    public R getMessageEventPage(Page page, MessageEvent messageEvent) {
        return R.ok(messageEventService.page(page, Wrappers.query(messageEvent)));
    }


    /**
     * 通过id查询消息事件
     * @param eventId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{eventId}" )
    @PreAuthorize("@pms.hasPermission('notify_messageevent_view')" )
    public R getById(@PathVariable("eventId" ) String eventId) {
        return R.ok(messageEventService.getById(eventId));
    }

    /**
     * 新增消息事件
     * @param messageEvent 消息事件
     * @return R
     */
    @ApiOperation(value = "新增消息事件", notes = "新增消息事件")
    @SysLog("新增消息事件" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('notify_messageevent_add')" )
    public R save(@RequestBody MessageEvent messageEvent) {
        return R.ok(messageEventService.save(messageEvent));
    }

    /**
     * 修改消息事件
     * @param messageEvent 消息事件
     * @return R
     */
    @ApiOperation(value = "修改消息事件", notes = "修改消息事件")
    @SysLog("修改消息事件" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('notify_messageevent_edit')" )
    public R updateById(@RequestBody MessageEvent messageEvent) {
        return R.ok(messageEventService.updateById(messageEvent));
    }

    /**
     * 通过id删除消息事件
     * @param eventId id
     * @return R
     */
    @ApiOperation(value = "通过id删除消息事件", notes = "通过id删除消息事件")
    @SysLog("通过id删除消息事件" )
    @DeleteMapping("/{eventId}" )
    @PreAuthorize("@pms.hasPermission('notify_messageevent_del')" )
    public R removeById(@PathVariable String eventId) {
        return R.ok(messageEventService.removeById(eventId));
    }

}
