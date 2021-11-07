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
import com.sunyard.woopay.service.payment.dto.RiskManageErrorLogDto;
import com.sunyard.woopay.service.payment.entity.RiskManageErrorLog;
import com.sunyard.woopay.service.payment.service.RiskManageErrorLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 风控异常交易记录表
 *
 * @author pigx code generator
 * @date 2021-07-26 10:07:36
 */
@RestController
@AllArgsConstructor
@RequestMapping("/riskmanageerrorlog" )
@Api(value = "riskmanageerrorlog", tags = "风控异常交易记录表管理")
public class RiskManageErrorLogController {

    private final RiskManageErrorLogService riskManageErrorLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param riskManageErrorLogDto 风控异常交易记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_riskmanageerrorlog_view')" )
    public R getRiskManageErrorLogPage(Page page, RiskManageErrorLogDto riskManageErrorLogDto) {
        return R.ok(riskManageErrorLogService.pageList(page, riskManageErrorLogDto));
    }


    /**
     * 通过id查询风控异常交易记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_riskmanageerrorlog_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(riskManageErrorLogService.getById(id));
    }

    /**
     * 新增风控异常交易记录表
     * @param riskManageErrorLog 风控异常交易记录表
     * @return R
     */
    @ApiOperation(value = "新增风控异常交易记录表", notes = "新增风控异常交易记录表")
    @SysLog("新增风控异常交易记录表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_riskmanageerrorlog_add')" )
    public R save(@RequestBody RiskManageErrorLog riskManageErrorLog) {
        return R.ok(riskManageErrorLogService.save(riskManageErrorLog));
    }

    /**
     * 修改风控异常交易记录表
     * @param riskManageErrorLog 风控异常交易记录表
     * @return R
     */
    @ApiOperation(value = "修改风控异常交易记录表", notes = "修改风控异常交易记录表")
    @SysLog("修改风控异常交易记录表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_riskmanageerrorlog_edit')" )
    public R updateById(@RequestBody RiskManageErrorLog riskManageErrorLog) {
        return R.ok(riskManageErrorLogService.updateById(riskManageErrorLog));
    }

    /**
     * 通过id删除风控异常交易记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除风控异常交易记录表", notes = "通过id删除风控异常交易记录表")
    @SysLog("通过id删除风控异常交易记录表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_riskmanageerrorlog_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(riskManageErrorLogService.removeById(id));
    }

}
