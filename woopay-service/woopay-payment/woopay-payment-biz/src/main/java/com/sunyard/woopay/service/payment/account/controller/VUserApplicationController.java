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

package com.sunyard.woopay.service.payment.account.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.account.service.VUserApplicationService;
import com.sunyard.woopay.service.payment.dto.VUserApplicationDto;
import com.sunyard.woopay.service.payment.entity.VUserApplication;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 用户进件申请表
 *
 * @author hwx
 * @date 2021-03-18 10:50:34
 */
@RestController
@AllArgsConstructor
@RequestMapping("/vuserapplication" )
@Api(value = "vuserapplication", tags = "用户进件申请表管理")
public class VUserApplicationController {

    private final VUserApplicationService vUserApplicationService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param vUserApplicationDto 用户进件申请表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_vuserapplication_view')" )
    public R getVUserApplicationPage(Page page, VUserApplicationDto vUserApplicationDto) {
        return R.ok(vUserApplicationService.pageList(page,vUserApplicationDto));
    }


    /**
     * 通过id查询用户进件申请表
     * @param applyId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{applyId}" )
    @PreAuthorize("@pms.hasPermission('base_vuserapplication_view')" )
    public R getById(@PathVariable("applyId" ) String applyId) {
        return R.ok(vUserApplicationService.getById(applyId));
    }

    /**
     * 新增用户进件申请表
     * @param vUserApplication 用户进件申请表
     * @return R
     */
    @ApiOperation(value = "新增用户进件申请表", notes = "新增用户进件申请表")
    @SysLog("新增用户进件申请表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_vuserapplication_add')" )
    public R save(@RequestBody VUserApplication vUserApplication) {
        return R.ok(vUserApplicationService.save(vUserApplication));
    }

    /**
     * 修改用户进件申请表
     * @param vUserApplication 用户进件申请表
     * @return R
     */
    @ApiOperation(value = "修改用户进件申请表", notes = "修改用户进件申请表")
    @SysLog("修改用户进件申请表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_vuserapplication_edit')" )
    public R updateById(@RequestBody VUserApplication vUserApplication) {
        return R.ok(vUserApplicationService.updateById(vUserApplication));
    }

    /**
     * 通过id删除用户进件申请表
     * @param applyId id
     * @return R
     */
    @ApiOperation(value = "通过id删除用户进件申请表", notes = "通过id删除用户进件申请表")
    @SysLog("通过id删除用户进件申请表" )
    @DeleteMapping("/{applyId}" )
    @PreAuthorize("@pms.hasPermission('base_vuserapplication_del')" )
    public R removeById(@PathVariable String applyId) {
        return R.ok(vUserApplicationService.removeById(applyId));
    }

}
