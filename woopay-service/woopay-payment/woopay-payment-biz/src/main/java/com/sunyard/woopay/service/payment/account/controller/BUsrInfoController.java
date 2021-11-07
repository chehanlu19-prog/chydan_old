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
import com.sunyard.woopay.service.payment.account.service.BUsrInfoService;
import com.sunyard.woopay.service.payment.entity.BUsrInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 业务用户信息表
 *
 * @author hwx
 * @date 2021-03-18 10:48:48
 */
@RestController
@AllArgsConstructor
@RequestMapping("/busrinfo" )
@Api(value = "busrinfo", tags = "业务用户信息表管理")
public class BUsrInfoController {

    private final BUsrInfoService bUsrInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param bUsrInfo 业务用户信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_busrinfo_view')" )
    public R getBUsrInfoPage(Page page, BUsrInfo bUsrInfo) {
        return R.ok(bUsrInfoService.pageList(page, bUsrInfo));
    }


    /**
     * 通过id查询业务用户信息表
     * @param userId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{userId}" )
    @PreAuthorize("@pms.hasPermission('base_busrinfo_view')" )
    public R getById(@PathVariable("userId" ) String userId) {
        return R.ok(bUsrInfoService.getById(userId));
    }

    /**
     * 新增业务用户信息表
     * @param bUsrInfo 业务用户信息表
     * @return R
     */
    @ApiOperation(value = "新增业务用户信息表", notes = "新增业务用户信息表")
    @SysLog("新增业务用户信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_busrinfo_add')" )
    public R save(@RequestBody BUsrInfo bUsrInfo) {
        return R.ok(bUsrInfoService.save(bUsrInfo));
    }

    /**
     * 修改业务用户信息表
     * @param bUsrInfo 业务用户信息表
     * @return R
     */
    @ApiOperation(value = "修改业务用户信息表", notes = "修改业务用户信息表")
    @SysLog("修改业务用户信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_busrinfo_edit')" )
    public R updateById(@RequestBody BUsrInfo bUsrInfo) {
        return R.ok(bUsrInfoService.updateById(bUsrInfo));
    }

    /**
     * 通过id删除业务用户信息表
     * @param userId id
     * @return R
     */
    @ApiOperation(value = "通过id删除业务用户信息表", notes = "通过id删除业务用户信息表")
    @SysLog("通过id删除业务用户信息表" )
    @DeleteMapping("/{userId}" )
    @PreAuthorize("@pms.hasPermission('base_busrinfo_del')" )
    public R removeById(@PathVariable String userId) {
        return R.ok(bUsrInfoService.removeById(userId));
    }


    @RequestMapping("/checkBizUser")
    public R checkBizUser(@RequestParam("bizUserId")String bizUserId){
        return  R.ok(bUsrInfoService.checkBizUser(bizUserId));
    }

}
