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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.recon.entity.BoaResultDetail;
import com.sunyard.woopay.service.recon.service.BoaResultDetailService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 对账结果明细表
 *
 * @author daoq.c
 * @date 2021-05-20 16:06:58
 */
@RestController
@AllArgsConstructor
@RequestMapping("/boaresultdetail" )
@Api(value = "boaresultdetail", tags = "对账结果明细表管理")
public class BoaResultDetailController {

    private final  BoaResultDetailService boaResultDetailService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param boaResultDetail 对账结果明细表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
//    @PreAuthorize("@pms.hasPermission('boa_boaresultdetail_view')" )
    public R getBoaResultDetailPage(Page page, BoaResultDetail boaResultDetail) {
        return R.ok(boaResultDetailService.pageList(page, boaResultDetail));
    }


    /**
     * 通过id查询对账结果明细表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('boa_boaresultdetail_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(boaResultDetailService.getById(id));
    }

    /**
     * 新增对账结果明细表
     * @param boaResultDetail 对账结果明细表
     * @return R
     */
    @ApiOperation(value = "新增对账结果明细表", notes = "新增对账结果明细表")
    @SysLog("新增对账结果明细表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('boa_boaresultdetail_add')" )
    public R save(@RequestBody BoaResultDetail boaResultDetail) {
        return R.ok(boaResultDetailService.save(boaResultDetail));
    }

    /**
     * 修改对账结果明细表
     * @param boaResultDetail 对账结果明细表
     * @return R
     */
    @ApiOperation(value = "修改对账结果明细表", notes = "修改对账结果明细表")
    @SysLog("修改对账结果明细表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('boa_boaresultdetail_edit')" )
    public R updateById(@RequestBody BoaResultDetail boaResultDetail) {
        return R.ok(boaResultDetailService.updateById(boaResultDetail));
    }

    /**
     * 通过id删除对账结果明细表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除对账结果明细表", notes = "通过id删除对账结果明细表")
    @SysLog("通过id删除对账结果明细表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('boa_boaresultdetail_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(boaResultDetailService.removeById(id));
    }

}
