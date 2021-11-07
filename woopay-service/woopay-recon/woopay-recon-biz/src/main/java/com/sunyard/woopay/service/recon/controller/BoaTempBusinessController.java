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
import com.sunyard.woopay.service.recon.entity.BoaTempBusiness;
import com.sunyard.woopay.service.recon.service.BoaTempBusinessService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 对账业务数据临时表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@RestController
@AllArgsConstructor
@RequestMapping("/boatempbusiness" )
@Api(value = "boatempbusiness", tags = "对账业务数据临时表管理")
public class BoaTempBusinessController {

    private final  BoaTempBusinessService boaTempBusinessService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param boaTempBusiness 对账业务数据临时表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('boa_boatempbusiness_view')" )
    public R getBoaTempBusinessPage(Page page, BoaTempBusiness boaTempBusiness) {
        return R.ok(boaTempBusinessService.page(page, Wrappers.query(boaTempBusiness)));
    }


    /**
     * 通过id查询对账业务数据临时表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('boa_boatempbusiness_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(boaTempBusinessService.getById(id));
    }

    /**
     * 新增对账业务数据临时表
     * @param boaTempBusiness 对账业务数据临时表
     * @return R
     */
    @ApiOperation(value = "新增对账业务数据临时表", notes = "新增对账业务数据临时表")
    @SysLog("新增对账业务数据临时表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('boa_boatempbusiness_add')" )
    public R save(@RequestBody BoaTempBusiness boaTempBusiness) {
        return R.ok(boaTempBusinessService.save(boaTempBusiness));
    }

    /**
     * 修改对账业务数据临时表
     * @param boaTempBusiness 对账业务数据临时表
     * @return R
     */
    @ApiOperation(value = "修改对账业务数据临时表", notes = "修改对账业务数据临时表")
    @SysLog("修改对账业务数据临时表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('boa_boatempbusiness_edit')" )
    public R updateById(@RequestBody BoaTempBusiness boaTempBusiness) {
        return R.ok(boaTempBusinessService.updateById(boaTempBusiness));
    }

    /**
     * 通过id删除对账业务数据临时表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除对账业务数据临时表", notes = "通过id删除对账业务数据临时表")
    @SysLog("通过id删除对账业务数据临时表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('boa_boatempbusiness_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(boaTempBusinessService.removeById(id));
    }

}
