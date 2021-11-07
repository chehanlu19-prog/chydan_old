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
import com.sunyard.woopay.service.message.entity.MessageEventRouteParam;
import com.sunyard.woopay.service.message.service.MessageEventRouteParamService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 消息事件路由参数
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:48
 */
@RestController
@AllArgsConstructor
@RequestMapping("/messageeventrouteparam" )
@Api(value = "messageeventrouteparam", tags = "消息事件路由参数管理")
public class MessageEventRouteParamController {

    private final  MessageEventRouteParamService messageEventRouteParamService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param messageEventRouteParam 消息事件路由参数
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('notify_messageeventrouteparam_view')" )
    public R getMessageEventRouteParamPage(Page page, MessageEventRouteParam messageEventRouteParam) {
        return R.ok(messageEventRouteParamService.page(page, Wrappers.query(messageEventRouteParam)));
    }


    /**
     * 通过id查询消息事件路由参数
     * @param routeParamId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{routeParamId}" )
    @PreAuthorize("@pms.hasPermission('notify_messageeventrouteparam_view')" )
    public R getById(@PathVariable("routeParamId" ) String routeParamId) {
        return R.ok(messageEventRouteParamService.getById(routeParamId));
    }

    /**
     * 新增消息事件路由参数
     * @param messageEventRouteParam 消息事件路由参数
     * @return R
     */
    @ApiOperation(value = "新增消息事件路由参数", notes = "新增消息事件路由参数")
    @SysLog("新增消息事件路由参数" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('notify_messageeventrouteparam_add')" )
    public R save(@RequestBody MessageEventRouteParam messageEventRouteParam) {
        return R.ok(messageEventRouteParamService.save(messageEventRouteParam));
    }

    /**
     * 修改消息事件路由参数
     * @param messageEventRouteParam 消息事件路由参数
     * @return R
     */
    @ApiOperation(value = "修改消息事件路由参数", notes = "修改消息事件路由参数")
    @SysLog("修改消息事件路由参数" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('notify_messageeventrouteparam_edit')" )
    public R updateById(@RequestBody MessageEventRouteParam messageEventRouteParam) {
        return R.ok(messageEventRouteParamService.updateById(messageEventRouteParam));
    }

    /**
     * 通过id删除消息事件路由参数
     * @param routeParamId id
     * @return R
     */
    @ApiOperation(value = "通过id删除消息事件路由参数", notes = "通过id删除消息事件路由参数")
    @SysLog("通过id删除消息事件路由参数" )
    @DeleteMapping("/{routeParamId}" )
    @PreAuthorize("@pms.hasPermission('notify_messageeventrouteparam_del')" )
    public R removeById(@PathVariable String routeParamId) {
        return R.ok(messageEventRouteParamService.removeById(routeParamId));
    }

}
