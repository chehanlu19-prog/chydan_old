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
import com.sunyard.woopay.service.recon.entity.BoaRuleCompare;
import com.sunyard.woopay.service.recon.service.BoaRuleCompareService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 对账数据比对规则
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@RestController
@AllArgsConstructor
@RequestMapping("/boarulecompare" )
@Api(value = "boarulecompare", tags = "对账数据比对规则管理")
public class BoaRuleCompareController {

    private final  BoaRuleCompareService boaRuleCompareService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param boaRuleCompare 对账数据比对规则
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('boa_boarulecompare_view')" )
    public R getBoaRuleComparePage(Page page, BoaRuleCompare boaRuleCompare) {
        return R.ok(boaRuleCompareService.page(page, Wrappers.query(boaRuleCompare)));
    }


    /**
     * 通过id查询对账数据比对规则
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('boa_boarulecompare_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(boaRuleCompareService.getById(id));
    }

    /**
     * 新增对账数据比对规则
     * @param boaRuleCompare 对账数据比对规则
     * @return R
     */
    @ApiOperation(value = "新增对账数据比对规则", notes = "新增对账数据比对规则")
    @SysLog("新增对账数据比对规则" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('boa_boarulecompare_add')" )
    public R save(@RequestBody BoaRuleCompare boaRuleCompare) {
        return R.ok(boaRuleCompareService.save(boaRuleCompare));
    }

    /**
     * 修改对账数据比对规则
     * @param boaRuleCompare 对账数据比对规则
     * @return R
     */
    @ApiOperation(value = "修改对账数据比对规则", notes = "修改对账数据比对规则")
    @SysLog("修改对账数据比对规则" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('boa_boarulecompare_edit')" )
    public R updateById(@RequestBody BoaRuleCompare boaRuleCompare) {
        return R.ok(boaRuleCompareService.updateById(boaRuleCompare));
    }

    /**
     * 通过id删除对账数据比对规则
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除对账数据比对规则", notes = "通过id删除对账数据比对规则")
    @SysLog("通过id删除对账数据比对规则" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('boa_boarulecompare_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(boaRuleCompareService.removeById(id));
    }

}
