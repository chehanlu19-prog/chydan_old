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

package com.sunyard.woopay.service.core.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.data.entity.CoreSignatoryPayLog;
import com.sunyard.woopay.service.core.service.CoreSignatoryPayLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 协议支付协议记录表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:32
 */
@RestController
@AllArgsConstructor
@RequestMapping("/coresignatorypaylog" )
@Api(value = "协议支付协议记录表管理", tags = "内部接口-协议支付协议记录表管理")
public class CoreSignatoryPayLogController {

    private final  CoreSignatoryPayLogService coreSignatoryPayLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param coreSignatoryPayLog 协议支付协议记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('core_coresignatorypaylog_view')" )
    public R getCoreSignatoryPayLogPage(Page page, CoreSignatoryPayLog coreSignatoryPayLog) {
        return R.ok(coreSignatoryPayLogService.page(page, Wrappers.query(coreSignatoryPayLog)));
    }


    /**
     * 通过id查询协议支付协议记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('core_coresignatorypaylog_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(coreSignatoryPayLogService.getById(id));
    }

    /**
     * 新增协议支付协议记录表
     * @param coreSignatoryPayLog 协议支付协议记录表
     * @return R
     */
    @ApiOperation(value = "新增协议支付协议记录表", notes = "新增协议支付协议记录表")
    @SysLog("新增协议支付协议记录表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('core_coresignatorypaylog_add')" )
    public R save(@RequestBody CoreSignatoryPayLog coreSignatoryPayLog) {
        return R.ok(coreSignatoryPayLogService.save(coreSignatoryPayLog));
    }

    /**
     * 修改协议支付协议记录表
     * @param coreSignatoryPayLog 协议支付协议记录表
     * @return R
     */
    @ApiOperation(value = "修改协议支付协议记录表", notes = "修改协议支付协议记录表")
    @SysLog("修改协议支付协议记录表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('core_coresignatorypaylog_edit')" )
    public R updateById(@RequestBody CoreSignatoryPayLog coreSignatoryPayLog) {
        return R.ok(coreSignatoryPayLogService.updateById(coreSignatoryPayLog));
    }

    /**
     * 通过id删除协议支付协议记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除协议支付协议记录表", notes = "通过id删除协议支付协议记录表")
    @SysLog("通过id删除协议支付协议记录表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('core_coresignatorypaylog_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(coreSignatoryPayLogService.removeById(id));
    }

}
