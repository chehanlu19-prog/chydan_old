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
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.manager.DepositFunderInfoManager;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import groovy.util.logging.Slf4j;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 保证金资方统计信息表
 *
 * @author pigx code generator
 * @date 2022-04-28 10:32:42
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/crdepositfunderinfo")
@Api(value = "crdepositfunderinfo", tags = "保证金资方统计信息表管理")
public class CrDepositFunderInfoController {

	private final CrDepositFunderInfoService crDepositFunderInfoService;

	@Autowired
	private final DepositFunderInfoManager depositFunderInfoManager;

	/**
	 * 分页查询
	 *
	 * @param page                分页对象
	 * @param crDepositFunderInfo 保证金资方统计信息表
	 * @return
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@GetMapping("/page")
	@PreAuthorize("@pms.hasPermission('generator_crdepositfunderinfo_view')")
	public R getCrDepositFunderInfoPage(Page page, CrDepositFunderInfo crDepositFunderInfo) {
		return R.ok(crDepositFunderInfoService.page(page, Wrappers.query(crDepositFunderInfo)));
	}


	/**
	 * 通过id查询保证金资方统计信息表
	 *
	 * @param id id
	 * @return R
	 */
	@ApiOperation(value = "通过id查询", notes = "通过id查询")
	@GetMapping("/{id}")
	@PreAuthorize("@pms.hasPermission('generator_crdepositfunderinfo_view')")
	public R getById(@PathVariable("id") Long id) {
		return R.ok(crDepositFunderInfoService.getById(id));
	}

	/**
	 * 新增保证金资方统计信息表
	 *
	 * @param crDepositFunderInfo 保证金资方统计信息表
	 * @return R
	 */
	@ApiOperation(value = "新增保证金资方统计信息表", notes = "新增保证金资方统计信息表")
	@SysLog("新增保证金资方统计信息表")
	@PostMapping
	@PreAuthorize("@pms.hasPermission('generator_crdepositfunderinfo_add')")
	public R save(@RequestBody CrDepositFunderInfo crDepositFunderInfo) {
		return R.ok(crDepositFunderInfoService.save(crDepositFunderInfo));
	}

	/**
	 * 修改保证金资方统计信息表
	 *
	 * @param crDepositFunderInfo 保证金资方统计信息表
	 * @return R
	 */
	@ApiOperation(value = "修改保证金资方统计信息表", notes = "修改保证金资方统计信息表")
	@SysLog("修改保证金资方统计信息表")
	@PutMapping
	@PreAuthorize("@pms.hasPermission('generator_crdepositfunderinfo_edit')")
	public R updateById(@RequestBody CrDepositFunderInfo crDepositFunderInfo) {
		return R.ok(crDepositFunderInfoService.updateById(crDepositFunderInfo));
	}

	/**
	 * 通过id删除保证金资方统计信息表
	 *
	 * @param id id
	 * @return R
	 */
	@ApiOperation(value = "通过id删除保证金资方统计信息表", notes = "通过id删除保证金资方统计信息表")
	@SysLog("通过id删除保证金资方统计信息表")
	@DeleteMapping("/{id}")
	@PreAuthorize("@pms.hasPermission('generator_crdepositfunderinfo_del')")
	public R removeById(@PathVariable Long id) {
		return R.ok(crDepositFunderInfoService.removeById(id));
	}


	/**
	 * 导出excel 表格
	 *
	 * @param crDepositFunderInfo 查询条件
	 * @return excel 文件流
	 */
	@ResponseExcel
	@GetMapping("/export")
	@PreAuthorize("@pms.hasPermission('credit_crdepositfunderinfo_export')")
	public List<CrDepositFunderInfo> export(CrDepositFunderInfo crDepositFunderInfo) {
		return crDepositFunderInfoService.list(Wrappers.query(crDepositFunderInfo));
	}

	/**
	 * 查询表中所有记录
	 *
	 * @return
	 */
	@Inner(value = false)
	//@PreAuthorize("@pms.hasPermission('credit_crdepositfunderinfo_view')")
	@GetMapping("/funderStatistics")
	public Rresult queryAll() {

		return Rresult.ok(crDepositFunderInfoService.queryAll(), "查询成功");
	}

	/**
	 * 保证金汇总，总金额，可用金额，冻结金额 更新时间
	 *
	 * @return
	 */

	@Inner(value = false)
	//@PreAuthorize("@pms.hasPermission('credit_crdepositfunderinfo_view')")
	@GetMapping("/funderTotal")
	public Rresult queryDepositAll() {
		return Rresult.ok(depositFunderInfoManager.queryTotalDeposit(), "查询成功");
	}

}
