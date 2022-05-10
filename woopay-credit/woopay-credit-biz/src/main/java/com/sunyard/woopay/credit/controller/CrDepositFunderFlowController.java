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
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.DepositPageReqDto;
import com.sunyard.woopay.credit.entity.CrDepositFunderFlow;
import com.sunyard.woopay.credit.manager.DepositFunderInfoManager;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;

/**
 * 保证金资方流水表
 *
 * @author pigx code generator
 * @date 2022-04-28 10:32:42
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/crdepositfunderflow")
@Api(value = "crdepositfunderflow", tags = "保证金资方流水表管理")
public class CrDepositFunderFlowController {

	private final CrDepositFunderFlowService crDepositFunderFlowService;


	@Autowired
	private DepositFunderInfoManager depositFunderInfoManager;

	/**
	 * 分页查询
	 *
	 * @param page                分页对象
	 * @param crDepositFunderFlow 保证金资方流水表
	 * @return
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@GetMapping("/page")
	@PreAuthorize("@pms.hasPermission('generator_crdepositfunderflow_view')")
	public R getCrDepositFunderFlowPage(Page page, CrDepositFunderFlow crDepositFunderFlow) {
		return R.ok(crDepositFunderFlowService.page(page, Wrappers.query(crDepositFunderFlow)));
	}


	/**
	 * 通过id查询保证金资方流水表
	 *
	 * @param id id
	 * @return R
	 */
	@ApiOperation(value = "通过id查询", notes = "通过id查询")
	@GetMapping("/{id}")
	@PreAuthorize("@pms.hasPermission('generator_crdepositfunderflow_view')")
	public R getById(@PathVariable("id") Long id) {
		return R.ok(crDepositFunderFlowService.getById(id));
	}

	/**
	 * 新增保证金资方流水表
	 *
	 * @param crDepositFunderFlow 保证金资方流水表
	 * @return R
	 */
	@ApiOperation(value = "新增保证金资方流水表", notes = "新增保证金资方流水表")
	@SysLog("新增保证金资方流水表")
	@PostMapping
	@PreAuthorize("@pms.hasPermission('generator_crdepositfunderflow_add')")
	public R save(@RequestBody CrDepositFunderFlow crDepositFunderFlow) {
		return R.ok(crDepositFunderFlowService.save(crDepositFunderFlow));
	}

	/**
	 * 修改保证金资方流水表
	 *
	 * @param crDepositFunderFlow 保证金资方流水表
	 * @return R
	 */
	@ApiOperation(value = "修改保证金资方流水表", notes = "修改保证金资方流水表")
	@SysLog("修改保证金资方流水表")
	@PutMapping
	@PreAuthorize("@pms.hasPermission('generator_crdepositfunderflow_edit')")
	public R updateById(@RequestBody CrDepositFunderFlow crDepositFunderFlow) {
		return R.ok(crDepositFunderFlowService.updateById(crDepositFunderFlow));
	}

	/**
	 * 通过id删除保证金资方流水表
	 *
	 * @param id id
	 * @return R
	 */
	@ApiOperation(value = "通过id删除保证金资方流水表", notes = "通过id删除保证金资方流水表")
	@SysLog("通过id删除保证金资方流水表")
	@DeleteMapping("/{id}")
	@PreAuthorize("@pms.hasPermission('generator_crdepositfunderflow_del')")
	public R removeById(@PathVariable Long id) {
		return R.ok(crDepositFunderFlowService.removeById(id));
	}


	/**
	 * 保证金流水下载
	 * @param dto
	 * @param response
	 */

	//@Inner(value = false)
	@GetMapping("/export")
	@PreAuthorize("@pms.hasPermission('credit_depositflow_export')")
	public void download(DepositPageReqDto dto, HttpServletResponse response) {
		log.info("保证金流水下载,参数:{}", dto);
		depositFunderInfoManager.depositDownload(dto, response);
	}

	/**
	 * 保证金流水表分页查询
	 *
	 * @param dto
	 * @return
	 */
	@PostMapping("/pageList")
	@PreAuthorize("@pms.hasPermission('credit_crdepositfunderflow_view')")
	public Rresult queryPageList(@RequestBody DepositPageReqDto dto) {
		log.info("保证金流水表分页查询,参数:{}", dto);
		return Rresult.ok(crDepositFunderFlowService.queryPageList(new Page(Long.parseLong(dto.getCurrent()), Long.parseLong(dto.getSize())), dto), "查询成功");
	}

	/**
	 * 查询链接地址
	 * 这个代码不应该放在这里,暂时放在这里
	 * @return
	 */

	@Inner(value = false)
	@PostMapping("/linkUrl")
	public R getLinkUrl(){
		return R.ok(depositFunderInfoManager.getUrlLink());
	}

}
