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

package com.sunyard.woopay.service.recon.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.ReconFile;
import com.sunyard.woopay.service.recon.service.ReconFileService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 对账文件表
 *
 * @author daoq.c
 * @date 2021-12-18 11:54:19
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/reconfile" )
@Api(value = "reconfile", tags = "对账文件表管理")
public class ReconFileController {

    private final  ReconFileService reconFileService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param reconFile 对账文件表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('recon_reconfile_view')" )
    public R getReconFilePage(Page page, ReconFile reconFile) {
        return R.ok(reconFileService.page(page, Wrappers.query(reconFile)));
    }


    /**
     * 通过id查询对账文件表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('recon_reconfile_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(reconFileService.getById(id));
    }

    /**
     * 新增对账文件表
     * @param reconFile 对账文件表
     * @return R
     */
    @ApiOperation(value = "新增对账文件表", notes = "新增对账文件表")
    @SysLog("新增对账文件表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('recon_reconfile_add')" )
    public R save(@RequestBody ReconFile reconFile) {
        return R.ok(reconFileService.save(reconFile));
    }

    /**
     * 修改对账文件表
     * @param reconFile 对账文件表
     * @return R
     */
    @ApiOperation(value = "修改对账文件表", notes = "修改对账文件表")
    @SysLog("修改对账文件表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('recon_reconfile_edit')" )
    public R updateById(@RequestBody ReconFile reconFile) {
        return R.ok(reconFileService.updateById(reconFile));
    }

    /**
     * 通过id删除对账文件表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除对账文件表", notes = "通过id删除对账文件表")
    @SysLog("通过id删除对账文件表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('recon_reconfile_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(reconFileService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param reconFile 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('recon_reconfile_export')" )
    public List<ReconFile> export(ReconFile reconFile) {
        return reconFileService.list(Wrappers.query(reconFile));
    }


}
