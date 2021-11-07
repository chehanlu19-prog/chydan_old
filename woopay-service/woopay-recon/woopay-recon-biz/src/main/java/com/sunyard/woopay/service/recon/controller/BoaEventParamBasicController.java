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
import com.sunyard.woopay.service.recon.entity.BoaEventParamBasic;
import com.sunyard.woopay.service.recon.service.BoaEventParamBasicService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 对账基础参数配置表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@RestController
@AllArgsConstructor
@RequestMapping("/boaeventparambasic" )
@Api(value = "boaeventparambasic", tags = "对账基础参数配置表管理")
public class BoaEventParamBasicController {

    private final  BoaEventParamBasicService boaEventParamBasicService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param boaEventParamBasic 对账基础参数配置表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('boa_boaeventparambasic_view')" )
    public R getBoaEventParamBasicPage(Page page, BoaEventParamBasic boaEventParamBasic) {
        return R.ok(boaEventParamBasicService.page(page, Wrappers.query(boaEventParamBasic)));
    }


    /**
     * 通过id查询对账基础参数配置表
     * @param basicParamId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{basicParamId}" )
    @PreAuthorize("@pms.hasPermission('boa_boaeventparambasic_view')" )
    public R getById(@PathVariable("basicParamId" ) String basicParamId) {
        return R.ok(boaEventParamBasicService.getById(basicParamId));
    }

    /**
     * 新增对账基础参数配置表
     * @param boaEventParamBasic 对账基础参数配置表
     * @return R
     */
    @ApiOperation(value = "新增对账基础参数配置表", notes = "新增对账基础参数配置表")
    @SysLog("新增对账基础参数配置表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('boa_boaeventparambasic_add')" )
    public R save(@RequestBody BoaEventParamBasic boaEventParamBasic) {
        return R.ok(boaEventParamBasicService.save(boaEventParamBasic));
    }

    /**
     * 修改对账基础参数配置表
     * @param boaEventParamBasic 对账基础参数配置表
     * @return R
     */
    @ApiOperation(value = "修改对账基础参数配置表", notes = "修改对账基础参数配置表")
    @SysLog("修改对账基础参数配置表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('boa_boaeventparambasic_edit')" )
    public R updateById(@RequestBody BoaEventParamBasic boaEventParamBasic) {
        return R.ok(boaEventParamBasicService.updateById(boaEventParamBasic));
    }

    /**
     * 通过id删除对账基础参数配置表
     * @param basicParamId id
     * @return R
     */
    @ApiOperation(value = "通过id删除对账基础参数配置表", notes = "通过id删除对账基础参数配置表")
    @SysLog("通过id删除对账基础参数配置表" )
    @DeleteMapping("/{basicParamId}" )
    @PreAuthorize("@pms.hasPermission('boa_boaeventparambasic_del')" )
    public R removeById(@PathVariable String basicParamId) {
        return R.ok(boaEventParamBasicService.removeById(basicParamId));
    }

}
