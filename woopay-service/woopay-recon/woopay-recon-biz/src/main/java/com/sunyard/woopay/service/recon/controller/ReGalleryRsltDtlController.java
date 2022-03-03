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
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.data.entity.ReGalleryRsltDtl;
import com.sunyard.woopay.service.recon.service.ReGalleryRsltDtlService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通道对账结果明细表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/regalleryrsltdtl" )
@Api(value = "regalleryrsltdtl", tags = "通道对账结果明细表管理")
public class ReGalleryRsltDtlController {

    private final ReGalleryRsltDtlService reGalleryRsltDtlService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param reGalleryRsltDtl 通道对账结果明细表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_regalleryrsltdtl_view')" )
    public R getReGalleryRsltDtlPage(Page page, ReGalleryRsltDtl reGalleryRsltDtl) {
        return R.ok(reGalleryRsltDtlService.page(page, Wrappers.query(reGalleryRsltDtl)));
    }


    /**
     * 通过id查询通道对账结果明细表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_regalleryrsltdtl_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(reGalleryRsltDtlService.getById(id));
    }

    /**
     * 新增通道对账结果明细表
     * @param reGalleryRsltDtl 通道对账结果明细表
     * @return R
     */
    @ApiOperation(value = "新增通道对账结果明细表", notes = "新增通道对账结果明细表")
    @SysLog("新增通道对账结果明细表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_regalleryrsltdtl_add')" )
    public R save(@RequestBody ReGalleryRsltDtl reGalleryRsltDtl) {
        return R.ok(reGalleryRsltDtlService.save(reGalleryRsltDtl));
    }

    /**
     * 修改通道对账结果明细表
     * @param reGalleryRsltDtl 通道对账结果明细表
     * @return R
     */
    @ApiOperation(value = "修改通道对账结果明细表", notes = "修改通道对账结果明细表")
    @SysLog("修改通道对账结果明细表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_regalleryrsltdtl_edit')" )
    public R updateById(@RequestBody ReGalleryRsltDtl reGalleryRsltDtl) {
        return R.ok(reGalleryRsltDtlService.updateById(reGalleryRsltDtl));
    }

    /**
     * 通过id删除通道对账结果明细表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除通道对账结果明细表", notes = "通过id删除通道对账结果明细表")
    @SysLog("通过id删除通道对账结果明细表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_regalleryrsltdtl_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(reGalleryRsltDtlService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param reGalleryRsltDtl 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_regalleryrsltdtl_export')" )
    public List<ReGalleryRsltDtl> export(ReGalleryRsltDtl reGalleryRsltDtl) {
        return reGalleryRsltDtlService.list(Wrappers.query(reGalleryRsltDtl));
    }
}
