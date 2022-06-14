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

package com.sunyard.woopay.credit.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.LoanCancelNotifyReqDto;
import com.sunyard.woopay.credit.entity.CrLoanCancelNotify;
import com.sunyard.woopay.credit.service.CrLoanCancelNotifyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资方放款取消通知表
 *
 * @author pigx code generator
 * @date 2022-05-30 17:14:31
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/crloancancelnotify" )
@Api(value = "crloancancelnotify", tags = "资方放款取消通知表管理")
public class CrLoanCancelNotifyController {

    private final CrLoanCancelNotifyService crLoanCancelNotifyService;

    /**
     * 分页查询
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @PostMapping("/page" )
   // @PreAuthorize("@pms.hasPermission('credit_loancancelnotify_view')" )
    public Rresult getCrLoanCancelNotifyPage(@RequestBody LoanCancelNotifyReqDto reqDto) {
		log.info("资方放款取消分页查询,请求参数:{}",reqDto);
        return Rresult.ok(crLoanCancelNotifyService.queryPage(new Page(Long.parseLong(reqDto.getCurrent()),Long.parseLong(reqDto.getSize())),reqDto));
    }


    /**
     * 通过id查询资方放款取消通知表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_crloancancelnotify_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(crLoanCancelNotifyService.getById(id));
    }

    /**
     * 新增资方放款取消通知表
     * @param crLoanCancelNotify 资方放款取消通知表
     * @return R
     */
    @ApiOperation(value = "新增资方放款取消通知表", notes = "新增资方放款取消通知表")
    @SysLog("新增资方放款取消通知表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_crloancancelnotify_add')" )
    public R save(@RequestBody CrLoanCancelNotify crLoanCancelNotify) {
        return R.ok(crLoanCancelNotifyService.save(crLoanCancelNotify));
    }

    /**
     * 修改资方放款取消通知表
     * @param crLoanCancelNotify 资方放款取消通知表
     * @return R
     */
    @ApiOperation(value = "修改资方放款取消通知表", notes = "修改资方放款取消通知表")
    @SysLog("修改资方放款取消通知表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_crloancancelnotify_edit')" )
    public R updateById(@RequestBody CrLoanCancelNotify crLoanCancelNotify) {
        return R.ok(crLoanCancelNotifyService.updateById(crLoanCancelNotify));
    }

    /**
     * 通过id删除资方放款取消通知表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除资方放款取消通知表", notes = "通过id删除资方放款取消通知表")
    @SysLog("通过id删除资方放款取消通知表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_crloancancelnotify_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(crLoanCancelNotifyService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param crLoanCancelNotify 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_crloancancelnotify_export')" )
    public List<CrLoanCancelNotify> export(CrLoanCancelNotify crLoanCancelNotify) {
        return crLoanCancelNotifyService.list(Wrappers.query(crLoanCancelNotify));
    }
}
