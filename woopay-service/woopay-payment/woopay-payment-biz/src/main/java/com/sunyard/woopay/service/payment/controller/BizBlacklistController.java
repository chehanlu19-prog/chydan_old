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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.entity.BizBlacklist;
import com.sunyard.woopay.service.payment.service.BizBlacklistService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 黑名单
 *
 * @author pigx code generator
 * @date 2021-07-20 09:42:22
 */
@RestController
@AllArgsConstructor
@RequestMapping("/bizblacklist" )
@Api(value = "bizblacklist", tags = "黑名单管理")
public class BizBlacklistController {

    private final BizBlacklistService bizBlacklistService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param bizBlacklist 黑名单
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_bizblacklist_view')" )
    public R getBizBlacklistPage(Page page, BizBlacklist bizBlacklist) {
        return R.ok(bizBlacklistService.pageList(page, bizBlacklist));
    }


    /**
     * 通过id查询黑名单
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizblacklist_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(bizBlacklistService.getById(id));
    }

    /**
     * 新增黑名单
     * @param bizBlacklist 黑名单
     * @return R
     */
    @ApiOperation(value = "新增黑名单", notes = "新增黑名单")
    @SysLog("新增黑名单" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_bizblacklist_add')" )
    public R save(@RequestBody BizBlacklist bizBlacklist) {
        return R.ok(bizBlacklistService.saveInfo(bizBlacklist));
    }

    /**
     * 修改黑名单
     * @param bizBlacklist 黑名单
     * @return R
     */
    @ApiOperation(value = "修改黑名单", notes = "修改黑名单")
    @SysLog("修改黑名单" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_bizblacklist_edit')" )
    public R updateById(@RequestBody BizBlacklist bizBlacklist) {
        return R.ok(bizBlacklistService.updateByInfo(bizBlacklist));
    }

    /**
     * 通过id删除黑名单
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除黑名单", notes = "通过id删除黑名单")
    @SysLog("通过id删除黑名单" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizblacklist_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(bizBlacklistService.removeById(id));
    }


    @RequestMapping("/checkBlack")
    public R checkBlack(@RequestParam(value = "bizSysId") String bizSysId,@RequestParam(value = "bizUserId") String bizUserId){
        return R.ok(bizBlacklistService.checkBlack(bizSysId,bizUserId));
    }

}
