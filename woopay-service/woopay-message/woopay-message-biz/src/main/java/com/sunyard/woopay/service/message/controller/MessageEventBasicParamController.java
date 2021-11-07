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
import com.sunyard.woopay.service.message.entity.MessageEventBasicParam;
import com.sunyard.woopay.service.message.service.MessageEventBasicParamService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 消息事件基础参数
 *
 * @author pigx code generator
 * @date 2021-04-08 20:14:48
 */
@RestController
@AllArgsConstructor
@RequestMapping("/messageeventbasicparam" )
@Api(value = "messageeventbasicparam", tags = "消息事件基础参数管理")
public class MessageEventBasicParamController {

    private final  MessageEventBasicParamService messageEventBasicParamService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param messageEventBasicParam 消息事件基础参数
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('notify_messageeventbasicparam_view')" )
    public R getMessageEventBasicParamPage(Page page, MessageEventBasicParam messageEventBasicParam) {
        return R.ok(messageEventBasicParamService.page(page, Wrappers.query(messageEventBasicParam)));
    }


    /**
     * 通过id查询消息事件基础参数
     * @param basicParamId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{basicParamId}" )
    @PreAuthorize("@pms.hasPermission('notify_messageeventbasicparam_view')" )
    public R getById(@PathVariable("basicParamId" ) String basicParamId) {
        return R.ok(messageEventBasicParamService.getById(basicParamId));
    }

    /**
     * 新增消息事件基础参数
     * @param messageEventBasicParam 消息事件基础参数
     * @return R
     */
    @ApiOperation(value = "新增消息事件基础参数", notes = "新增消息事件基础参数")
    @SysLog("新增消息事件基础参数" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('notify_messageeventbasicparam_add')" )
    public R save(@RequestBody MessageEventBasicParam messageEventBasicParam) {
        return R.ok(messageEventBasicParamService.save(messageEventBasicParam));
    }

    /**
     * 修改消息事件基础参数
     * @param messageEventBasicParam 消息事件基础参数
     * @return R
     */
    @ApiOperation(value = "修改消息事件基础参数", notes = "修改消息事件基础参数")
    @SysLog("修改消息事件基础参数" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('notify_messageeventbasicparam_edit')" )
    public R updateById(@RequestBody MessageEventBasicParam messageEventBasicParam) {
        return R.ok(messageEventBasicParamService.updateById(messageEventBasicParam));
    }

    /**
     * 通过id删除消息事件基础参数
     * @param basicParamId id
     * @return R
     */
    @ApiOperation(value = "通过id删除消息事件基础参数", notes = "通过id删除消息事件基础参数")
    @SysLog("通过id删除消息事件基础参数" )
    @DeleteMapping("/{basicParamId}" )
    @PreAuthorize("@pms.hasPermission('notify_messageeventbasicparam_del')" )
    public R removeById(@PathVariable String basicParamId) {
        return R.ok(messageEventBasicParamService.removeById(basicParamId));
    }

}
