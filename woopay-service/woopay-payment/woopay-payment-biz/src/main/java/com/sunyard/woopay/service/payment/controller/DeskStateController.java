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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.entity.DeskState;
import com.sunyard.woopay.service.payment.service.DeskStateService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 
 *
 * @author pigx code generator
 * @date 2021-07-05 11:08:19
 */
@RestController
@AllArgsConstructor
@RequestMapping("/deskstate" )
@Api(value = "deskstate", tags = "管理")
public class DeskStateController {

    private final DeskStateService deskStateService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param deskState 
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_deskstate_view')" )
    public R getDeskStatePage(Page page, DeskState deskState) {
    	deskState.setSize(null);
        return R.ok(deskStateService.page(page, Wrappers.query(deskState)));
    }


    /**
     * 通过id查询
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_deskstate_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(deskStateService.getById(id));
    }

    /**
     * 新增
     * @param deskState 
     * @return R
     */
    @ApiOperation(value = "新增", notes = "新增")
    @SysLog("新增" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_deskstate_add')" )
    public R save(@RequestBody DeskState deskState) {
        return R.ok(deskStateService.save(deskState));
    }

    /**
     * 修改
     * @param deskState 
     * @return R
     */
    @ApiOperation(value = "修改", notes = "修改")
    @SysLog("修改" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_deskstate_edit')" )
    public R updateById(@RequestBody DeskState deskState) {
        return R.ok(deskStateService.updateById(deskState));
    }

    /**
     * 通过id删除
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除", notes = "通过id删除")
    @SysLog("通过id删除" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_deskstate_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(deskStateService.removeById(id));
    }

}
