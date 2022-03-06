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
import com.sunyard.woopay.data.entity.ReGalleryBillData;
import com.sunyard.woopay.service.recon.service.ReGalleryBillDataService;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通道账单数据表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/regallerybilldata" )
@Api(value = "regallerybilldata", tags = "通道账单数据表管理")
public class ReGalleryBillDataController {

    private final ReGalleryBillDataService reGalleryBillDataService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param reGalleryBillData 通道账单数据表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_regallerybilldata_view')" )
    public R getReGalleryBillDataPage(Page page, ReGalleryBillData reGalleryBillData) {
        return R.ok(reGalleryBillDataService.page(page, Wrappers.query(reGalleryBillData)));
    }


    /**
     * 通过id查询通道账单数据表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_regallerybilldata_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(reGalleryBillDataService.getById(id));
    }

    /**
     * 新增通道账单数据表
     * @param reGalleryBillData 通道账单数据表
     * @return R
     */
    @ApiOperation(value = "新增通道账单数据表", notes = "新增通道账单数据表")
    @SysLog("新增通道账单数据表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_regallerybilldata_add')" )
    public R save(@RequestBody ReGalleryBillData reGalleryBillData) {
        return R.ok(reGalleryBillDataService.save(reGalleryBillData));
    }

    /**
     * 修改通道账单数据表
     * @param reGalleryBillData 通道账单数据表
     * @return R
     */
    @ApiOperation(value = "修改通道账单数据表", notes = "修改通道账单数据表")
    @SysLog("修改通道账单数据表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_regallerybilldata_edit')" )
    public R updateById(@RequestBody ReGalleryBillData reGalleryBillData) {
        return R.ok(reGalleryBillDataService.updateById(reGalleryBillData));
    }

    /**
     * 通过id删除通道账单数据表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除通道账单数据表", notes = "通过id删除通道账单数据表")
    @SysLog("通过id删除通道账单数据表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_regallerybilldata_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(reGalleryBillDataService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param reGalleryBillData 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_regallerybilldata_export')" )
    public List<ReGalleryBillData> export(ReGalleryBillData reGalleryBillData) {
        return reGalleryBillDataService.list(Wrappers.query(reGalleryBillData));
    }
}
