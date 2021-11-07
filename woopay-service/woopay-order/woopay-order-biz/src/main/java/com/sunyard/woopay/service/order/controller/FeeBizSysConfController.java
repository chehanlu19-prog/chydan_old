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

package com.sunyard.woopay.service.order.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.order.po.FeeBizSysConf;
import com.sunyard.woopay.service.order.service.FeeBizSysConfService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 业务系统信息表
 *
 * @author wd
 * @date 2021-04-16 10:40:38
 */
@RestController
@AllArgsConstructor
@RequestMapping("/feebizsysconf" )
@Api(value = "feebizsysconf", tags = "业务系统信息表管理")
public class FeeBizSysConfController {

    private final  FeeBizSysConfService feeBizSysConfService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param feeBizSysConf 业务系统信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
//    @PreAuthorize("@pms.hasPermission('order_feebizsysconf_view')" )
    public R getFeeBizSysConfPage(Page page, FeeBizSysConf feeBizSysConf) {
        return R.ok(feeBizSysConfService.page(page, Wrappers.query(feeBizSysConf)));
    }


    /**
     * 通过id查询业务系统信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过biz_sys_id查询", notes = "通过biz_sys_id查询")
    @GetMapping("/{id}" )
//    @PreAuthorize("@pms.hasPermission('order_feebizsysconf_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(feeBizSysConfService.selectFeeConfByBizSysId(id));
    }

    /**
     * 新增业务系统信息表
     * @param feeBizSysConf 业务系统信息表
     * @return R
     */
    @ApiOperation(value = "新增业务系统信息表", notes = "新增业务系统信息表")
    @SysLog("新增业务系统信息表" )
    @PostMapping
//    @PreAuthorize("@pms.hasPermission('order_feebizsysconf_add')" )
    public R save(@RequestBody FeeBizSysConf feeBizSysConf) {
        return R.ok(feeBizSysConfService.saveInfo(feeBizSysConf));
    }

    /**
     * 修改业务系统信息表
     * @param feeBizSysConf 业务系统信息表
     * @return R
     */
    @ApiOperation(value = "修改业务系统信息表", notes = "修改业务系统信息表")
    @SysLog("修改业务系统信息表" )
    @PutMapping
//    @PreAuthorize("@pms.hasPermission('order_feebizsysconf_edit')" )
    public R updateById(@RequestBody FeeBizSysConf feeBizSysConf) {
        return R.ok(feeBizSysConfService.updateInfo(feeBizSysConf));
    }

    /**
     * 通过id删除业务系统信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除业务系统信息表", notes = "通过id删除业务系统信息表")
    @SysLog("通过id删除业务系统信息表" )
    @DeleteMapping("/{id}" )
//    @PreAuthorize("@pms.hasPermission('order_feebizsysconf_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(feeBizSysConfService.removeById(id));
    }

    /**
     * 根据bizSysId + feeType，查询业务系统手续费
     * @param bizSysId
     * @param feeType
     * @return
     */
    @Inner(value = false)
    @RequestMapping("/findFeeBizSysConf.do")
    public R findFeeBizSysConf(@RequestParam(value = "bizSysId") String bizSysId, @RequestParam(value = "type") String type, @RequestParam(value = "feeType") String feeType) {
        return R.ok(feeBizSysConfService.findFeeConf(bizSysId, type,feeType));
    }

    @RequestMapping("/checkFeeBizSysConf.do")
    public R checkFeeBizSysConf(@RequestParam(value = "bizSysId") String bizSysId, @RequestParam(value = "feeType") String feeType, @RequestParam(value = "type") String type) {
        return R.ok(feeBizSysConfService.checkFeeConf(bizSysId, feeType,type));
    }

}
