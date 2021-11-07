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

package com.sunyard.woopay.service.payment.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.entity.BizSysMchInfo;
import com.sunyard.woopay.service.payment.service.BizSysMchInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;


/**
 * 业务系统商户信息表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:35
 */
@RestController
@AllArgsConstructor
@RequestMapping("/bizsysmchinfo" )
@Api(value = "bizsysmchinfo", tags = "业务系统商户信息表管理")
public class BizSysMchInfoController {

    private final BizSysMchInfoService bizSysMchInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param bizSysMchInfo 业务系统商户信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_bizsysmchinfo_view')" )
    public R getBizSysMchInfoPage(Page page, BizSysMchInfo bizSysMchInfo) {
        return R.ok(bizSysMchInfoService.page(page, Wrappers.query(bizSysMchInfo)));
    }


    /**
     * 通过id查询业务系统商户信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizsysmchinfo_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(bizSysMchInfoService.getById(id));
    }

    /**
     * 新增业务系统商户信息表
     * @param bizSysMchInfo 业务系统商户信息表
     * @return R
     */
    @ApiOperation(value = "新增业务系统商户信息表", notes = "新增业务系统商户信息表")
    @SysLog("新增业务系统商户信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_bizsysmchinfo_add')" )
    public R save(@RequestBody BizSysMchInfo bizSysMchInfo) {
         bizSysMchInfo.setCrtTime(LocalDateTime.now());
         bizSysMchInfo.setUpdTime(LocalDateTime.now());
        return R.ok(bizSysMchInfoService.save(bizSysMchInfo));
    }

    /**
     * 修改业务系统商户信息表
     * @param bizSysMchInfo 业务系统商户信息表
     * @return R
     */
    @ApiOperation(value = "修改业务系统商户信息表", notes = "修改业务系统商户信息表")
    @SysLog("修改业务系统商户信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_bizsysmchinfo_edit')" )
    public R updateById(@RequestBody BizSysMchInfo bizSysMchInfo) {
        bizSysMchInfo.setUpdTime(LocalDateTime.now());
        return R.ok(bizSysMchInfoService.updateById(bizSysMchInfo));
    }

    /**
     * 通过id删除业务系统商户信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除业务系统商户信息表", notes = "通过id删除业务系统商户信息表")
    @SysLog("通过id删除业务系统商户信息表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizsysmchinfo_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(bizSysMchInfoService.removeById(id));
    }

    /**
     * 根据商户号查询商户信息
     * @param bizMchId 用户名
     * @return
     */
    @GetMapping("/details/{bizMchId}")
    public R details(@PathVariable String bizMchId) {
        BizSysMchInfo condition = new BizSysMchInfo();
        condition.setBizMchId(bizMchId);
        return R.ok(bizSysMchInfoService.getOne(new QueryWrapper<>(condition)));
    }

}
