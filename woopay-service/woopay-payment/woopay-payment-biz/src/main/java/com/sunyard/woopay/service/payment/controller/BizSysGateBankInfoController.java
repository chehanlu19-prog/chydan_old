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
import com.sunyard.woopay.service.payment.entity.BizSysGateBankInfo;
import com.sunyard.woopay.service.payment.service.BizSysGateBankInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 业务系统网关银行表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:36
 */
@RestController
@AllArgsConstructor
@RequestMapping("/bizsysgatebankinfo")
@Api(value = "bizsysgatebankinfo", tags = "业务系统网关银行表管理")
public class BizSysGateBankInfoController {

	private final BizSysGateBankInfoService bizSysGateBankInfoService;

	/**
	 * 分页查询
	 *
	 * @param page               分页对象
	 * @param bizSysGateBankInfo 业务系统网关银行表
	 * @return
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@GetMapping("/page")
	@PreAuthorize("@pms.hasPermission('base_bizsysgatebankinfo_view')")
	public R getBizSysGateBankInfoPage(Page page, BizSysGateBankInfo bizSysGateBankInfo) {
//        QueryWrapper queryWrapper=new QueryWrapper();
//        queryWrapper.eq(bizSysGateBankInfo.getBizSysId()!=null,"biz_sys_id",bizSysGateBankInfo.getBizSysId())
//                .eq(bizSysGateBankInfo.getGateBankId()!=null,"gate_bank_id",bizSysGateBankInfo.getGateBankId())
//                .like(bizSysGateBankInfo.getGateBankName()!=null,"gate_bank_name",bizSysGateBankInfo.getGateBankName())
//                .eq(bizSysGateBankInfo.getStatus()!=null,"status",bizSysGateBankInfo.getStatus())
//                .ne("status","D");
//        return R.ok(bizSysGateBankInfoService.page(page, queryWrapper));
		return R.ok(bizSysGateBankInfoService.listAll(page, bizSysGateBankInfo));
	}


	/**
	 * 通过id查询业务系统网关银行表
	 *
	 * @param id id
	 * @return R
	 */
	@ApiOperation(value = "通过id查询", notes = "通过id查询")
	@GetMapping("/{id}")
	@PreAuthorize("@pms.hasPermission('base_bizsysgatebankinfo_view')")
	public R getById(@PathVariable("id") String id) {
		return R.ok(bizSysGateBankInfoService.getById(id));
	}

	/**
	 * 新增业务系统网关银行表
	 *
	 * @param bizSysGateBankInfo 业务系统网关银行表
	 * @return R
	 */
	@ApiOperation(value = "新增业务系统网关银行表", notes = "新增业务系统网关银行表")
	@SysLog("新增业务系统网关银行表")
	@PostMapping
	@PreAuthorize("@pms.hasPermission('base_bizsysgatebankinfo_add')")
	public R save(@RequestBody BizSysGateBankInfo bizSysGateBankInfo) {
		return R.ok(bizSysGateBankInfoService.save(bizSysGateBankInfo));
	}

	/**
	 * 修改业务系统网关银行表
	 *
	 * @param bizSysGateBankInfo 业务系统网关银行表
	 * @return R
	 */
	@ApiOperation(value = "修改业务系统网关银行表", notes = "修改业务系统网关银行表")
	@SysLog("修改业务系统网关银行表")
	@PutMapping
	@PreAuthorize("@pms.hasPermission('base_bizsysgatebankinfo_edit')")
	public R updateById(@RequestBody BizSysGateBankInfo bizSysGateBankInfo) {
		return R.ok(bizSysGateBankInfoService.updateById(bizSysGateBankInfo));
	}

	/**
	 * 通过id删除业务系统网关银行表
	 *
	 * @param id id
	 * @return R
	 */
	@ApiOperation(value = "通过id删除业务系统网关银行表", notes = "通过id删除业务系统网关银行表")
	@SysLog("通过id删除业务系统网关银行表")
	@DeleteMapping("/{id}")
	@PreAuthorize("@pms.hasPermission('base_bizsysgatebankinfo_del')")
	public R removeById(@PathVariable String id) {
		return R.ok(bizSysGateBankInfoService.removeById(id));
	}

	/**
	 * 根据网通过网关银行编号查询查询业务网关银行信息-查重重复
	 *
	 * @param gateBankId
	 * @return
	 */
	@ApiOperation(value = "通过网关银行编号查询", notes = "通过网关银行编号查询")
	@GetMapping("/aateBankInfo/{gate_bank_id}")
	@PreAuthorize("@pms.hasPermission('base_bizsysinfo_view')")
	public R getOne(@PathVariable("gate_bank_id") String gateBankId) {
		return R.ok(bizSysGateBankInfoService.getOne(gateBankId));
	}

	/**
	 * 查询网关银行编号---下拉框
	 */
	@GetMapping("/getBankName")
	public R getBankName() {
		Page page = new Page();
		BizSysGateBankInfo info = new BizSysGateBankInfo();
		return R.ok(bizSysGateBankInfoService.selectAll(info));
	}

	/**
	 * 根据网通过网关银行编号查询查询业务网关银行信息-查重重复
	 *
	 * @param bizSysGateBankInfo
	 * @return
	 */
	@ApiOperation(value = "通过网关银行编号查询", notes = "通过网关银行编号查询")
	@PostMapping("/gateBankInfo/check")
	public R getOneByName(@RequestBody BizSysGateBankInfo bizSysGateBankInfo) {
		return R.ok(bizSysGateBankInfoService.getOneByName(bizSysGateBankInfo));
	}

	/**
	 * 获取账户路由数据字典
	 *
	 * @param bizSysId
	 * @return
	 */
	@GetMapping("/getBankNameBySys")
	public R getBankNameBysysid(@Param("bizSysId") String bizSysId) {
		if ("1".equals(bizSysId)) {
			bizSysId = "";
		}
		return R.ok(bizSysGateBankInfoService.getBankName(bizSysId));
	}

}
