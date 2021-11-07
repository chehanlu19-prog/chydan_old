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

package com.sunyard.woopay.service.calc.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.calc.entity.FileRecord;
import com.sunyard.woopay.service.calc.service.FileRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 *  统一文件上传表
 *
 * @author pigx code generator
 * @date 2021-03-24 17:03:36
 */
@RestController
@AllArgsConstructor
@RequestMapping("/filerecord" )
@Api(value = "filerecord", tags = " 统一文件上传表管理")
public class FileRecordController {

    private final FileRecordService fileRecordService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param fileRecord  统一文件上传表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('txn.base_filerecord_view')" )
    public R getFileRecordPage(Page page, FileRecord fileRecord) {
        return R.ok(fileRecordService.page(page, Wrappers.query(fileRecord)));
    }

    /**
     * 通过id查询 统一文件上传表
     * @param fileRecord
     * @return R
     */
	@ApiOperation(value = "通过id查询", notes = "通过id查询")
	@PostMapping("/getById")
	public R getById(@RequestBody String  fileRecord) {
		return R.ok(fileRecordService.getById(fileRecord));
	}

    /**
     * 新增 统一文件上传表
     * @param fileRecord  统一文件上传表
     * @return R
     */
    @ApiOperation(value = "新增 统一文件上传表", notes = "新增 统一文件上传表")
    @SysLog("新增 统一文件上传表" )
    @PostMapping
    public R save(@RequestBody FileRecord fileRecord) {
        return R.ok(fileRecordService.save(fileRecord));
    }

    /**
     * 修改 统一文件上传表
     * @param fileRecord  统一文件上传表
     * @return R
     */
    @ApiOperation(value = "修改 统一文件上传表", notes = "修改 统一文件上传表")
    @SysLog("修改 统一文件上传表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('txn.base_filerecord_edit')" )
    public R updateById(@RequestBody FileRecord fileRecord) {
        return R.ok(fileRecordService.updateById(fileRecord));
    }

    /**
     * 通过id删除 统一文件上传表
     * @param fileId id
     * @return R
     */
    @ApiOperation(value = "通过id删除 统一文件上传表", notes = "通过id删除 统一文件上传表")
    @SysLog("通过id删除 统一文件上传表" )
    @DeleteMapping("/{fileId}" )
    @PreAuthorize("@pms.hasPermission('txn.base_filerecord_del')" )
    public R removeById(@PathVariable String fileId) {
        return R.ok(fileRecordService.removeById(fileId));
    }

}
