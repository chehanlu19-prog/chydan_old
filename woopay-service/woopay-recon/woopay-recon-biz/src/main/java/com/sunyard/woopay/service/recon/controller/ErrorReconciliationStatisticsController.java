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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.recon.dto.ErrorReconciliationStatisticsDto;
import com.sunyard.woopay.service.recon.entity.ErrorReconciliationStatistics;
import com.sunyard.woopay.service.recon.service.ErrorReconciliationStatisticsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 差错对账统计
 *
 * @author pigx code generator
 * @date 2021-05-31 15:06:09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/errorstatistics" )
@Api(value = "errorstatistics", tags = "差错对账统计管理")
public class ErrorReconciliationStatisticsController {

    private final  ErrorReconciliationStatisticsService errorReconciliationStatisticsService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param errorReconciliationStatisticsDto 差错对账统计
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('boa_errorstatistics_view')" )
    public R getErrorReconciliationStatisticsPage(Page page, ErrorReconciliationStatisticsDto errorReconciliationStatisticsDto) {
        return R.ok(errorReconciliationStatisticsService.pageList(page, errorReconciliationStatisticsDto));
    }


    /**
     * 通过id查询差错对账统计
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('boa_errorstatistics_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(errorReconciliationStatisticsService.getById(id));
    }

    /**
     * 新增差错对账统计
     * @param errorReconciliationStatistics 差错对账统计
     * @return R
     */
    @ApiOperation(value = "新增差错对账统计", notes = "新增差错对账统计")
    @SysLog("新增差错对账统计" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('boa_errorstatistics_add')" )
    public R save(@RequestBody ErrorReconciliationStatistics errorReconciliationStatistics) {
        return R.ok(errorReconciliationStatisticsService.save(errorReconciliationStatistics));
    }

    /**
     * 修改差错对账统计
     * @param errorReconciliationStatistics 差错对账统计
     * @return R
     */
    @ApiOperation(value = "修改差错对账统计", notes = "修改差错对账统计")
    @SysLog("修改差错对账统计" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('boa_errorstatistics_edit')" )
    public R updateById(@RequestBody ErrorReconciliationStatistics errorReconciliationStatistics) {
        return R.ok(errorReconciliationStatisticsService.updateById(errorReconciliationStatistics));
    }

    /**
     * 通过id删除差错对账统计
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除差错对账统计", notes = "通过id删除差错对账统计")
    @SysLog("通过id删除差错对账统计" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('boa_errorstatistics_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(errorReconciliationStatisticsService.removeById(id));
    }


    /**
     * 分页查询
     * @param page 分页对象
     * @param errorReconciliationStatisticsDto 差错对账统计
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/selectErrorForm" )
//    @PreAuthorize("@pms.hasPermission('boa_errorstatisticsform_view')" )
    public R selectErrorForm(Page page, ErrorReconciliationStatisticsDto errorReconciliationStatisticsDto) {
        return R.ok(errorReconciliationStatisticsService.selectErrorForm(page, errorReconciliationStatisticsDto));
    }

}
