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
import com.sunyard.woopay.service.payment.entity.BizUploadFileInfo;
import com.sunyard.woopay.service.payment.service.BizUploadFileInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 上传文件信息表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:35
 */
@RestController
@AllArgsConstructor
@RequestMapping("/bizuploadfileinfo" )
@Api(value = "bizuploadfileinfo", tags = "上传文件信息表管理")
public class BizUploadFileInfoController {

    private final BizUploadFileInfoService bizUploadFileInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param bizUploadFileInfo 上传文件信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_bizuploadfileinfo_view')" )
    public R getBizUploadFileInfoPage(Page page, BizUploadFileInfo bizUploadFileInfo) {
        return R.ok(bizUploadFileInfoService.page(page, Wrappers.query(bizUploadFileInfo)));
    }


    /**
     * 通过id查询上传文件信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizuploadfileinfo_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(bizUploadFileInfoService.getById(id));
    }

    /**
     * 新增上传文件信息表
     * @param bizUploadFileInfo 上传文件信息表
     * @return R
     */
    @ApiOperation(value = "新增上传文件信息表", notes = "新增上传文件信息表")
    @SysLog("新增上传文件信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_bizuploadfileinfo_add')" )
    public R save(@RequestBody BizUploadFileInfo bizUploadFileInfo) {
        return R.ok(bizUploadFileInfoService.save(bizUploadFileInfo));
    }

    /**
     * 修改上传文件信息表
     * @param bizUploadFileInfo 上传文件信息表
     * @return R
     */
    @ApiOperation(value = "修改上传文件信息表", notes = "修改上传文件信息表")
    @SysLog("修改上传文件信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_bizuploadfileinfo_edit')" )
    public R updateById(@RequestBody BizUploadFileInfo bizUploadFileInfo) {
        return R.ok(bizUploadFileInfoService.updateById(bizUploadFileInfo));
    }

    /**
     * 通过id删除上传文件信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除上传文件信息表", notes = "通过id删除上传文件信息表")
    @SysLog("通过id删除上传文件信息表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizuploadfileinfo_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(bizUploadFileInfoService.removeById(id));
    }

}
