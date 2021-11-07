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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.recon.entity.BoaEventParamChannel;
import com.sunyard.woopay.service.recon.service.BoaEventParamChannelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 对账事件账单下载通道配置
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@RestController
@AllArgsConstructor
@RequestMapping("/boaeventparamchannel" )
@Api(value = "boaeventparamchannel", tags = "对账事件账单下载通道配置管理")
public class BoaEventParamChannelController {

    private final  BoaEventParamChannelService boaEventParamChannelService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param boaEventParamChannel 对账事件账单下载通道配置
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('boa_boaeventparamchannel_view')" )
    public R getBoaEventParamChannelPage(Page page, BoaEventParamChannel boaEventParamChannel) {
        return R.ok(boaEventParamChannelService.page(page, Wrappers.query(boaEventParamChannel)));
    }


    /**
     * 通过id查询对账事件账单下载通道配置
     * @param channelParamId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{channelParamId}" )
    @PreAuthorize("@pms.hasPermission('boa_boaeventparamchannel_view')" )
    public R getById(@PathVariable("channelParamId" ) String channelParamId) {
        return R.ok(boaEventParamChannelService.getById(channelParamId));
    }

    /**
     * 新增对账事件账单下载通道配置
     * @param boaEventParamChannel 对账事件账单下载通道配置
     * @return R
     */
    @ApiOperation(value = "新增对账事件账单下载通道配置", notes = "新增对账事件账单下载通道配置")
    @SysLog("新增对账事件账单下载通道配置" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('boa_boaeventparamchannel_add')" )
    public R save(@RequestBody BoaEventParamChannel boaEventParamChannel) {
        return R.ok(boaEventParamChannelService.save(boaEventParamChannel));
    }

    /**
     * 修改对账事件账单下载通道配置
     * @param boaEventParamChannel 对账事件账单下载通道配置
     * @return R
     */
    @ApiOperation(value = "修改对账事件账单下载通道配置", notes = "修改对账事件账单下载通道配置")
    @SysLog("修改对账事件账单下载通道配置" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('boa_boaeventparamchannel_edit')" )
    public R updateById(@RequestBody BoaEventParamChannel boaEventParamChannel) {
        return R.ok(boaEventParamChannelService.updateById(boaEventParamChannel));
    }

    /**
     * 通过id删除对账事件账单下载通道配置
     * @param channelParamId id
     * @return R
     */
    @ApiOperation(value = "通过id删除对账事件账单下载通道配置", notes = "通过id删除对账事件账单下载通道配置")
    @SysLog("通过id删除对账事件账单下载通道配置" )
    @DeleteMapping("/{channelParamId}" )
    @PreAuthorize("@pms.hasPermission('boa_boaeventparamchannel_del')" )
    public R removeById(@PathVariable String channelParamId) {
        return R.ok(boaEventParamChannelService.removeById(channelParamId));
    }

}
