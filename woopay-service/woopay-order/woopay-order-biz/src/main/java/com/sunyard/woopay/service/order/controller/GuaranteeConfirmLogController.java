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

package com.sunyard.woopay.service.order.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.order.po.GuaranteeConfirmLog;
import com.sunyard.woopay.service.order.service.GuaranteeConfirmLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 担保交易确认流水表
 *
 * @author diao.w
 * @date 2021-04-30 11:21:11
 */
@RestController
@AllArgsConstructor
@RequestMapping("/guaranteeconfirmlog" )
@Api(value = "guaranteeconfirmlog", tags = "担保交易确认流水表管理")
public class GuaranteeConfirmLogController {

    private final  GuaranteeConfirmLogService guaranteeConfirmLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param guaranteeConfirmLog 担保交易确认流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('service.order_guaranteeconfirmlog_view')" )
    public R getGuaranteeConfirmLogPage(Page page, GuaranteeConfirmLog guaranteeConfirmLog) {
        return R.ok(guaranteeConfirmLogService.page(page, Wrappers.query(guaranteeConfirmLog)));
    }


    /**
     * 通过id查询担保交易确认流水表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('service.order_guaranteeconfirmlog_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(guaranteeConfirmLogService.getById(id));
    }

    /**
     * 新增担保交易确认流水表
     * @param guaranteeConfirmLog 担保交易确认流水表
     * @return R
     */
    @ApiOperation(value = "新增担保交易确认流水表", notes = "新增担保交易确认流水表")
    @SysLog("新增担保交易确认流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('service.order_guaranteeconfirmlog_add')" )
    public R save(@RequestBody GuaranteeConfirmLog guaranteeConfirmLog) {
        return R.ok(guaranteeConfirmLogService.save(guaranteeConfirmLog));
    }

    /**
     * 修改担保交易确认流水表
     * @param guaranteeConfirmLog 担保交易确认流水表
     * @return R
     */
    @ApiOperation(value = "修改担保交易确认流水表", notes = "修改担保交易确认流水表")
    @SysLog("修改担保交易确认流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('service.order_guaranteeconfirmlog_edit')" )
    public R updateById(@RequestBody GuaranteeConfirmLog guaranteeConfirmLog) {
        return R.ok(guaranteeConfirmLogService.updateById(guaranteeConfirmLog));
    }

    /**
     * 通过id删除担保交易确认流水表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除担保交易确认流水表", notes = "通过id删除担保交易确认流水表")
    @SysLog("通过id删除担保交易确认流水表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('service.order_guaranteeconfirmlog_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(guaranteeConfirmLogService.removeById(id));
    }

	/**
	 * 根据确认结算请求流水号查询担保交易确认流水
	 * @param reqConfirmId
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/selectGuaranteeLogByReq.do")
	ResponseDto<GuaranteeConfirmLog> selectGuaranteeLogByReq(@RequestParam("reqConfirmId") String reqConfirmId){
		return guaranteeConfirmLogService.selectGuaranteeLogByReq(reqConfirmId);
	}

	/**
	 * 创建担保确认交易流水
	 * @param guaranteeConfirmLog
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/saveGuaranteeConfirmLog.do")
	ResponseDto saveGuaranteeConfirmLog(@RequestBody GuaranteeConfirmLog guaranteeConfirmLog){
		return ResponseDto.successResp(guaranteeConfirmLogService.saveGuaranteeConfirmLog(guaranteeConfirmLog));
	}

}
