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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.order.po.RefOrdOnlineLog;
import com.sunyard.woopay.service.order.service.RefOrdOnlineLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 线上退款日志表
 *
 * @author pigx code generator
 * @date 2021-03-09 14:32:27
 */
@RestController
@AllArgsConstructor
@RequestMapping("/refordonlinelog" )
@Api(value = "refordonlinelog", tags = "线上退款日志表管理")
public class RefOrdOnlineLogController {

    private final  RefOrdOnlineLogService refOrdOnlineLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param refOrdOnlineLog 线上退款日志表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('service.order_refordonlinelog_view')" )
    public R getRefOrdOnlineLogPage(Page page, RefOrdOnlineLog refOrdOnlineLog) {
        return R.ok(refOrdOnlineLogService.page(page, Wrappers.query(refOrdOnlineLog)));
    }


    /**
     * 通过id查询线上退款日志表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('service.order_refordonlinelog_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(refOrdOnlineLogService.getById(id));
    }

    /**
     * 新增线上退款日志表
     * @param refOrdOnlineLog 线上退款日志表
     * @return R
     */
    @ApiOperation(value = "新增线上退款日志表", notes = "新增线上退款日志表")
    @SysLog("新增线上退款日志表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('service.order_refordonlinelog_add')" )
    public R save(@RequestBody RefOrdOnlineLog refOrdOnlineLog) {
        return R.ok(refOrdOnlineLogService.save(refOrdOnlineLog));
    }

    /**
     * 修改线上退款日志表
     * @param refOrdOnlineLog 线上退款日志表
     * @return R
     */
    @ApiOperation(value = "修改线上退款日志表", notes = "修改线上退款日志表")
    @SysLog("修改线上退款日志表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('service.order_refordonlinelog_edit')" )
    public R updateById(@RequestBody RefOrdOnlineLog refOrdOnlineLog) {
        return R.ok(refOrdOnlineLogService.updateById(refOrdOnlineLog));
    }

    /**
     * 通过id删除线上退款日志表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除线上退款日志表", notes = "通过id删除线上退款日志表")
    @SysLog("通过id删除线上退款日志表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('service.order_refordonlinelog_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(refOrdOnlineLogService.removeById(id));
    }

	/**
	 * 创建退款主订单流水
	 * @param refOrdOnlineLog
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/insertRefOrdOnlineLog.do")
	ResponseDto insertRefOrdOnlineLog(@RequestBody RefOrdOnlineLog refOrdOnlineLog){
		return ResponseDto.successResp(refOrdOnlineLogService.save(refOrdOnlineLog));
	}

    /**
     * 根据sys_id，ref_ord_id获取线上退款日志表
     * @param refOrdOnlineLog refOrdOnlineLog
     * @return R
     */
    @GetMapping("/getFormData" )
    public R getPayChnLog(RefOrdOnlineLog refOrdOnlineLog) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq(refOrdOnlineLog.getBizSysId()!=null,"biz_sys_id",refOrdOnlineLog.getBizSysId())
                .eq(refOrdOnlineLog.getRefOrdId()!=null,"ref_ord_id",refOrdOnlineLog.getRefOrdId());
        return R.ok(refOrdOnlineLogService.getOne(queryWrapper));
    }

}
