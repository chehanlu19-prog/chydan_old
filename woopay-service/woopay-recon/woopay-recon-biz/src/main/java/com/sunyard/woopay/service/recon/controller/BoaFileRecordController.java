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
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.recon.dto.BoaFileRecordDto;
import com.sunyard.woopay.service.recon.entity.BoaFileRecord;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.service.BoaFileRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 对账文件生成记录表
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@RestController
@AllArgsConstructor
@RequestMapping("/boafilerecord" )
@Api(value = "boafilerecord", tags = "对账文件生成记录表管理")
public class BoaFileRecordController {

    private final  BoaFileRecordService boaFileRecordService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param boaFileRecordDto 对账文件生成记录表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('boa_boafilerecord_view')" )
    public R getBoaFileRecordPage(Page page, BoaFileRecordDto boaFileRecordDto) {
        return R.ok(boaFileRecordService.pageList(page,boaFileRecordDto));

    }


    /**
     * 通过id查询对账文件生成记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('boa_boafilerecord_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(boaFileRecordService.getById(id));
    }

    /**
     * 新增对账文件生成记录表
     * @param boaFileRecord 对账文件生成记录表
     * @return R
     */
    @ApiOperation(value = "新增对账文件生成记录表", notes = "新增对账文件生成记录表")
    @SysLog("新增对账文件生成记录表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('boa_boafilerecord_add')" )
    public R save(@RequestBody BoaFileRecord boaFileRecord) {
        return R.ok(boaFileRecordService.save(boaFileRecord));
    }

    /**
     * 修改对账文件生成记录表
     * @param boaFileRecord 对账文件生成记录表
     * @return R
     */
    @ApiOperation(value = "修改对账文件生成记录表", notes = "修改对账文件生成记录表")
    @SysLog("修改对账文件生成记录表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('boa_boafilerecord_edit')" )
    public R updateById(@RequestBody BoaFileRecord boaFileRecord) {
        return R.ok(boaFileRecordService.updateById(boaFileRecord));
    }

    /**
     * 通过id删除对账文件生成记录表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除对账文件生成记录表", notes = "通过id删除对账文件生成记录表")
    @SysLog("通过id删除对账文件生成记录表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('boa_boafilerecord_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(boaFileRecordService.removeById(id));
    }

	/**
	 * 对账单下载
	 * @param bizSysId
	 * @param billType
	 * @param boaDate
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/downloadBill")
	public ResponseDto downloadBill(@RequestParam("bizSysId") String bizSysId, @RequestParam("billType") String billType, @RequestParam("boaDate") String boaDate) {
		try{
			return ResponseDto.successResp(boaFileRecordService.downloadBill(bizSysId,billType,boaDate));
		}catch (BoaException e){
			return ResponseDto.failureResp(e.getErrCode(),e.getMessage());
		}catch (Exception e){
			return ResponseDto.failureResp("400089","系统未知异常！");
		}
	}
}
