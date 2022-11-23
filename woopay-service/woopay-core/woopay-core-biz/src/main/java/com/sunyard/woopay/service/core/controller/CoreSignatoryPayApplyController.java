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
import com.sunyard.woopay.data.entity.CoreSignatoryPayApply;
import com.sunyard.woopay.service.core.service.CoreSignatoryPayApplyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 协议支付申请记录
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:37
 */
@RestController
@AllArgsConstructor
@RequestMapping("/coresignatorypayapply" )
@Api(value = "协议支付申请记录管理", tags = "内部接口-协议支付申请记录管理")
public class CoreSignatoryPayApplyController {

    private final  CoreSignatoryPayApplyService coreSignatoryPayApplyService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param coreSignatoryPayApply 协议支付申请记录
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('core_coresignatorypayapply_view')" )
    public R getCoreSignatoryPayApplyPage(Page page, CoreSignatoryPayApply coreSignatoryPayApply) {
        return R.ok(coreSignatoryPayApplyService.page(page, Wrappers.query(coreSignatoryPayApply)));
    }


    /**
     * 通过id查询协议支付申请记录
     * @param applyId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{applyId}" )
    @PreAuthorize("@pms.hasPermission('core_coresignatorypayapply_view')" )
    public R getById(@PathVariable("applyId" ) String applyId) {
        return R.ok(coreSignatoryPayApplyService.getById(applyId));
    }

    /**
     * 新增协议支付申请记录
     * @param coreSignatoryPayApply 协议支付申请记录
     * @return R
     */
    @ApiOperation(value = "新增协议支付申请记录", notes = "新增协议支付申请记录")
    @SysLog("新增协议支付申请记录" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('core_coresignatorypayapply_add')" )
    public R save(@RequestBody CoreSignatoryPayApply coreSignatoryPayApply) {
        return R.ok(coreSignatoryPayApplyService.save(coreSignatoryPayApply));
    }

    /**
     * 修改协议支付申请记录
     * @param coreSignatoryPayApply 协议支付申请记录
     * @return R
     */
    @ApiOperation(value = "修改协议支付申请记录", notes = "修改协议支付申请记录")
    @SysLog("修改协议支付申请记录" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('core_coresignatorypayapply_edit')" )
    public R updateById(@RequestBody CoreSignatoryPayApply coreSignatoryPayApply) {
        return R.ok(coreSignatoryPayApplyService.updateById(coreSignatoryPayApply));
    }

    /**
     * 通过id删除协议支付申请记录
     * @param applyId id
     * @return R
     */
    @ApiOperation(value = "通过id删除协议支付申请记录", notes = "通过id删除协议支付申请记录")
    @SysLog("通过id删除协议支付申请记录" )
    @DeleteMapping("/{applyId}" )
    @PreAuthorize("@pms.hasPermission('core_coresignatorypayapply_del')" )
    public R removeById(@PathVariable String applyId) {
        return R.ok(coreSignatoryPayApplyService.removeById(applyId));
    }

}
