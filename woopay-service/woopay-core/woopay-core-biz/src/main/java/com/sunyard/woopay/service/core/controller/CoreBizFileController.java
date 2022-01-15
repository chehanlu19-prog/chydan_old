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
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.CoreBizFile;
import com.sunyard.woopay.service.core.service.CoreBizFileService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 业务文件表
 *
 * @author pigx code generator
 * @date 2022-01-12 12:14:23
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/corebizfile" )
@Api(value = "corebizfile", tags = "业务文件表管理")
public class CoreBizFileController {

    private final  CoreBizFileService coreBizFileService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param coreBizFile 业务文件表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('core_corebizfile_view')" )
    public R getCoreBizFilePage(Page page, CoreBizFile coreBizFile) {
        return R.ok(coreBizFileService.pageInfo(page, coreBizFile));
    }


    /**
     * 通过id查询业务文件表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('core_corebizfile_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(coreBizFileService.getById(id));
    }

    /**
     * 新增业务文件表
     * @param coreBizFile 业务文件表
     * @return R
     */
    @ApiOperation(value = "新增业务文件表", notes = "新增业务文件表")
    @SysLog("新增业务文件表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('core_corebizfile_add')" )
    public R save(@RequestBody CoreBizFile coreBizFile) {
        return R.ok(coreBizFileService.save(coreBizFile));
    }

    /**
     * 修改业务文件表
     * @param coreBizFile 业务文件表
     * @return R
     */
    @ApiOperation(value = "修改业务文件表", notes = "修改业务文件表")
    @SysLog("修改业务文件表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('core_corebizfile_edit')" )
    public R updateById(@RequestBody CoreBizFile coreBizFile) {
        return R.ok(coreBizFileService.updateById(coreBizFile));
    }

    /**
     * 通过id删除业务文件表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除业务文件表", notes = "通过id删除业务文件表")
    @SysLog("通过id删除业务文件表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('core_corebizfile_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(coreBizFileService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param coreBizFile 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('core_corebizfile_export')" )
    public List<CoreBizFile> export(CoreBizFile coreBizFile) {
        return coreBizFileService.list(Wrappers.query(coreBizFile));
    }

	/**
	 * 获取文件
	 * @param bucket 桶名称
	 * @param fileName 文件空间/名称
	 * @param response
	 * @return
	 */
	@Inner(false)
	@GetMapping("/{bucket}/{fileName}")
	public void file(@PathVariable String bucket, @PathVariable String fileName, HttpServletResponse response) {
		coreBizFileService.getFile(bucket, fileName, response);
	}
}
