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
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.CoreCodeInfo;
import com.sunyard.woopay.service.core.dto.req.ReGeneStaticCodeReqDto;
import com.sunyard.woopay.service.core.dto.req.StatCodeDownloadReqDto;
import com.sunyard.woopay.service.core.dto.req.StatCodeSaveDto;
import com.sunyard.woopay.service.core.dto.resp.StaticCodeFlagRespDto;
import com.sunyard.woopay.service.core.manager.CoreCodeInfoManager;
import com.sunyard.woopay.service.core.service.CoreCodeInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 静态码信息表
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:22
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/corecodeinfo")
@Api(value = "corecodeinfo", tags = "静态码信息表管理")
public class CoreCodeInfoController {

	private final CoreCodeInfoService coreCodeInfoService;

	@Autowired
	private CoreCodeInfoManager coreCodeInfoManager;

	/**
	 * 分页查询
	 *
	 * @param page         分页对象
	 * @param coreCodeInfo 静态码信息表
	 * @return
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@GetMapping("/page")
	@PreAuthorize("@pms.hasPermission('core_corecodeinfo_view')")
	public R getCoreCodeInfoPage(Page page, CoreCodeInfo coreCodeInfo) {
		return R.ok(coreCodeInfoService.page(page, Wrappers.query(coreCodeInfo)));
	}


	/**
	 * 通过id查询静态码信息表
	 *
	 * @param id id
	 * @return R
	 */
	@ApiOperation(value = "通过id查询", notes = "通过id查询")
	@GetMapping("/{id}")
	@PreAuthorize("@pms.hasPermission('core_corecodeinfo_view')")
	public R getById(@PathVariable("id") String id) {
		return R.ok(coreCodeInfoService.getById(id));
	}

	/**
	 * 新增静态码信息表
	 *
	 * @param statCodeSaveDto 静态码信息表
	 * @return R
	 */
	@ApiOperation(value = "新增静态码信息表", notes = "新增静态码信息表")
	@SysLog("新增静态码信息表")
	@PostMapping("generate")
	@PreAuthorize("@pms.hasPermission('core_staticcode_gene')")
	public R save(@RequestBody StatCodeSaveDto statCodeSaveDto) {
		WoopayUser woopayUser = SecurityUtils.getUser();
		return coreCodeInfoManager.saveStatCodeInfo(woopayUser, statCodeSaveDto);
	}

	@ApiOperation(value = "重新生成静态二维码", notes = "重新生成静态二维码")
	@SysLog("重新生成静态二维码")
	@PostMapping(value = "reGenerate")
	@PreAuthorize("@pms.hasPermission('core_staticcode_regenerate')")
	public R reGenerate(@RequestBody ReGeneStaticCodeReqDto reqDto) {
		log.info("重新生成静态二维码入参:{}",reqDto);
		WoopayUser woopayUser = SecurityUtils.getUser();
		return coreCodeInfoManager.reGenerateStatCodeInfo(woopayUser, reqDto);
	}
	/**
	 * 修改静态码信息表
	 *
	 * @param coreCodeInfo 静态码信息表
	 * @return R
	 */
	@ApiOperation(value = "修改静态码信息表", notes = "修改静态码信息表")
	@SysLog("修改静态码信息表")
	@PutMapping
	@PreAuthorize("@pms.hasPermission('core_corecodeinfo_edit')")
	public R updateById(@RequestBody CoreCodeInfo coreCodeInfo) {
		return R.ok(coreCodeInfoService.updateById(coreCodeInfo));
	}

	/**
	 * 通过id删除静态码信息表
	 *
	 * @param id id
	 * @return R
	 */
	@ApiOperation(value = "通过id删除静态码信息表", notes = "通过id删除静态码信息表")
	@SysLog("通过id删除静态码信息表")
	@DeleteMapping("/{id}")
	@PreAuthorize("@pms.hasPermission('core_corecodeinfo_del')")
	public R removeById(@PathVariable String id) {
		return R.ok(coreCodeInfoService.removeById(id));
	}


	/**
	 * 导出excel 表格
	 *
	 * @param coreCodeInfo 查询条件
	 * @return excel 文件流
	 */
	@ResponseExcel
	@GetMapping("/export")
	@PreAuthorize("@pms.hasPermission('core_corecodeinfo_export')")
	public List<CoreCodeInfo> export(CoreCodeInfo coreCodeInfo) {
		return coreCodeInfoService.list(Wrappers.query(coreCodeInfo));
	}

	/**
	 * 下载二维码
	 * @param statCodeDownloadReqDto
	 * @param httpResponse
	 */
	@ApiOperation(value = "下载静态码",notes = "下载静态码")
	@PostMapping("/download")
	@PreAuthorize("@pms.hasPermission('core_staticcode_download')")
	public void downloadCode(@RequestBody StatCodeDownloadReqDto statCodeDownloadReqDto, HttpServletResponse httpResponse) {
		WoopayUser user = SecurityUtils.getUser();
		coreCodeInfoManager.downloadStaticCode(user, statCodeDownloadReqDto, httpResponse);
	}

	@ApiOperation(value = "查询未生成静态码门店数量",notes = "查询未生成静态码门店数量")
	@PostMapping(value = "allStoreStaticCodeGeneQuery")
	public R<StaticCodeFlagRespDto> queryNotGenerateStaticCodeNum() {
		WoopayUser woopayUser = SecurityUtils.getUser();
		return coreCodeInfoManager.queryNotGenerateStaticCodeNum(woopayUser);
	}

}
