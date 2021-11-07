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
import com.sunyard.woopay.service.payment.entity.BizSysMchGateConf;
import com.sunyard.woopay.service.payment.service.BizSysMchGateConfService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 网关业务配置管理表
 *
 * @author pigx code generator
 * @date 2021-01-14 16:33:43
 */
@RestController
@AllArgsConstructor
@RequestMapping("/bizsysmchgateconf" )
@Api(value = "bizsysmchgateconf", tags = "网关业务配置管理表管理")
public class BizSysMchGateConfController {

    private final BizSysMchGateConfService bizSysMchGateConfService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param bizSysMchGateConf 网关业务配置管理表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_bizsysmchgateconf_view')" )
    public R getBizSysMchGateConfPage(Page page, BizSysMchGateConf bizSysMchGateConf) {
        QueryWrapper queryWrapper=new QueryWrapper();
        queryWrapper.eq(bizSysMchGateConf.getBizSysId()!=null,"biz_sys_id",bizSysMchGateConf.getBizSysId())
                .eq(bizSysMchGateConf.getGateBankId()!=null,"gate_bank_id",bizSysMchGateConf.getGateBankId())
                .eq(bizSysMchGateConf.getRouteId()!=null,"route_id",bizSysMchGateConf.getRouteId())
                .ne("status","D");
        return R.ok(bizSysMchGateConfService.page(page, Wrappers.query(bizSysMchGateConf)));
    }


    /**
     * 通过id查询网关业务配置管理表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizsysmchgateconf_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(bizSysMchGateConfService.getById(id));
    }

    /**
     * 新增网关业务配置管理表
     * @param bizSysMchGateConf 网关业务配置管理表
     * @return R
     */
    @ApiOperation(value = "新增网关业务配置管理表", notes = "新增网关业务配置管理表")
    @SysLog("新增网关业务配置管理表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_bizsysmchgateconf_add')" )
    public R save(@RequestBody BizSysMchGateConf bizSysMchGateConf) {
        return R.ok(bizSysMchGateConfService.save(bizSysMchGateConf));
    }

    /**
     * 修改网关业务配置管理表
     * @param bizSysMchGateConf 网关业务配置管理表
     * @return R
     */
    @ApiOperation(value = "修改网关业务配置管理表", notes = "修改网关业务配置管理表")
    @SysLog("修改网关业务配置管理表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_bizsysmchgateconf_edit')" )
    public R updateById(@RequestBody BizSysMchGateConf bizSysMchGateConf) {
        return R.ok(bizSysMchGateConfService.updateById(bizSysMchGateConf));
    }

    /**
     * 通过id删除网关业务配置管理表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除网关业务配置管理表", notes = "通过id删除网关业务配置管理表")
    @SysLog("通过id删除网关业务配置管理表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizsysmchgateconf_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(bizSysMchGateConfService.removeById(id));
    }

    @PostMapping("/check")
    @ApiOperation(value = "校验是否已存在该业务配置",notes = "校验是否已存在该业务配置")
    public R checkMchGateConf(@RequestBody BizSysMchGateConf bizSysMchGateConf){
        return R.ok(bizSysMchGateConfService.checkMchGateConf(bizSysMchGateConf));
    }

}
