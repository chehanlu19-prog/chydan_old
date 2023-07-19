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
import com.kuye.chydan.service.core.dto.card.OrganCardBatchQueryReqDto;
import com.kuye.chydan.service.core.dto.card.OrganCardQueryReqDto;
import com.kuye.chydan.service.core.dto.card.OrganCardQueryRespDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.po.OrgExpandResultDto;
import com.sunyard.woopay.service.core.manager.CoreOrganManager;
import com.sunyard.woopay.service.core.manager.OrganAndExpandManager;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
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


/**
 * 机构信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 14:32:48
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/coreorganinfo")
@Api(value = "机构信息表管理", tags = "内部接口-机构信息表管理")
public class CoreOrganInfoController {

	private final CoreOrganInfoService coreOrganInfoService;

	@Autowired
	private CoreOrganManager coreOrganManager;

	@Autowired
	private OrganAndExpandManager organAndExpandManager;

	/**
	 * 分页查询
	 *
	 * @param page          分页对象
	 * @param coreOrganInfo 机构信息表
	 * @return
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@GetMapping("/page")
	@PreAuthorize("@pms.hasPermission('core_coreorganinfo_view')")
	public R getCoreOrganInfoPage(Page page, CoreOrganInfo coreOrganInfo) {
		return coreOrganInfoService.pageList(page, coreOrganInfo);
	}


	/**
	 * 通过id查询机构信息表
	 *
	 * @param organId id
	 * @return R
	 */
	@ApiOperation(value = "通过id查询", notes = "通过id查询")
	@GetMapping("/{organId}")
	@PreAuthorize("@pms.hasPermission('core_coreorganinfo_view')")
	public R getById(@PathVariable("organId") String organId) {
		return R.ok(coreOrganInfoService.getById(organId));
	}

	/**
	 * 新增机构信息表
	 *
	 * @param coreOrganInfo 机构信息表
	 * @return R
	 */
	@ApiOperation(value = "新增机构信息表", notes = "新增机构信息表")
	@SysLog("新增机构信息表")
	@PostMapping
	@PreAuthorize("@pms.hasPermission('core_coreorganinfo_add')")
	public R save(@RequestBody CoreOrganInfo coreOrganInfo) {
		Boolean info = coreOrganInfoService.saveInfo(coreOrganInfo);
		if (info) {
			return R.ok(null, "添加成功");
		} else {
			return R.failed("添加失败");
		}

	}

	/**
	 * 修改机构信息表
	 *
	 * @param coreOrganInfo 机构信息表
	 * @return R
	 */
	@ApiOperation(value = "修改机构信息表", notes = "修改机构信息表")
	@SysLog("修改机构信息表")
	@PutMapping
	@PreAuthorize("@pms.hasPermission('core_coreorganinfo_edit')")
	public R updateById(@RequestBody CoreOrganInfo coreOrganInfo) {
		log.info("修改机构信息表入参:{}",coreOrganInfo);
		Boolean info = coreOrganInfoService.update(Wrappers.lambdaUpdate(CoreOrganInfo.class)
				.eq(CoreOrganInfo::getOrganId,coreOrganInfo.getOrganId())
				.set(CoreOrganInfo::getType,coreOrganInfo.getType())
				.set(CoreOrganInfo::getName,coreOrganInfo.getName())
				.set(CoreOrganInfo::getUniqueId,coreOrganInfo.getUniqueId())
				.set(CoreOrganInfo::getContactPerson,coreOrganInfo.getContactPerson())
				.set(CoreOrganInfo::getContactPersonPhone,coreOrganInfo.getContactPersonPhone())
				.set(CoreOrganInfo::getContentLibraryId,coreOrganInfo.getContentLibraryId())
				.set(CoreOrganInfo::getCardId,coreOrganInfo.getCardId())
				.set(CoreOrganInfo::getStaticCodeUrl,coreOrganInfo.getStaticCodeUrl())
		);
		if (info) {
			return R.ok("修改成功");
		} else {
			return R.failed("修改失败");
		}
	}

	/**
	 * 通过id删除机构信息表
	 *
	 * @param organId id
	 * @return R
	 */
	@ApiOperation(value = "通过id删除机构信息表", notes = "通过id删除机构信息表")
	@SysLog("通过id删除机构信息表")
	@DeleteMapping("/{organId}")
	@PreAuthorize("@pms.hasPermission('core_coreorganinfo_del')")
	public R removeById(@PathVariable String organId) {
		Boolean info = coreOrganInfoService.deleteById(organId);
		if (info) {
			return R.ok(null, "删除成功");
		} else {
			return R.failed("添加失败");
		}
	}

	@ApiOperation(value = "获取平台信息", notes = "获取平台信息")
	@SysLog("获取平台信息")
	@GetMapping("/info/get")
	public R getPTDetail() {
		return R.ok(coreOrganInfoService.getPTDetail());
	}

	@ApiOperation(value = "修改平台信息", notes = "修改平台信息")
	@SysLog("修改平台信息")
	@PostMapping("/AddOrUpd")
	public R AddOrUpd(@RequestBody CoreOrganInfo coreOrganInfo) {
		return R.ok(coreOrganInfoService.AddOrUpd(coreOrganInfo));
	}

	/**
	 * 校验平台名称不可重复
	 *
	 * @param coreOrganInfo
	 * @return
	 */
	@PostMapping("/checkName/check")
	public R checkName(@RequestBody CoreOrganInfo coreOrganInfo) {
		return R.ok(coreOrganInfoService.checkName(coreOrganInfo));
	}

	/**
	 * 获取资方/商户/平台下拉列表数据
	 *
	 * @param type
	 * @return R
	 */
//	@SysLog("获取资方/商户/平台下拉列表数据")
	@GetMapping("/selectDic")
//	@Inner(value = false)
	@ApiOperation(value = "获取机构下拉列表数据-资方/商户使用，通过机构类型分别获取", notes = "获取机构下拉列表数据-资方/商户使用，通过机构类型分别获取")
	public R selectDic(@Param("type") String type) {
		return R.ok(coreOrganInfoService.selectDic(type));
	}

	/**
	 * 获取资方/商户/平台下拉列表数据
	 *
	 * @return R
	 */
//	@SysLog("获取机构下拉列表数据")
	@GetMapping("/all/selectDic")
	@ApiOperation(value = "获取机构下拉列表数据-平台使用", notes = "获取机构下拉列表数据-平台使用")
	public R selectDicAll() {
		return R.ok(coreOrganInfoService.selectDicAll());
	}

	/**
	 * 查询所有-有用的--资方的信息-对管理端
	 *
	 * @return
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@GetMapping("/funder")
	@PreAuthorize("@pms.hasPermission('core_funderorganinfo_view')")
	public Rresult getFundersInfo() {
		return Rresult.ok(coreOrganInfoService.queryAllFunderInfo(), "查询成功");
	}

	/**
	 * 管理端通过id查询机构信息表+扩展表,目前适用于富盛
	 *
	 * @param organId id
	 * @return R
	 */
//	@Inner(value = false)
	@ApiOperation(value = "通过id查询机构信息表+扩展表", notes = "通过id查询机构信息表+扩展表")
	@GetMapping("/andExpand")
	@PreAuthorize("@pms.hasPermission('core_coreorganinfo_view')")
	public Rresult getOrganAndExpandById(String organId) {
		OrgExpandResultDto resultDto = coreOrganInfoService.queryOrganAndExpandInfo(organId);
		if (resultDto != null) {
			log.info("根据organID:{}查询到资方基础信息和计费规则管理信息为:{}", organId, resultDto);
			return Rresult.ok(resultDto);
		}
		return Rresult.failed(ResultCode.FAIL.getCode(), ResultCode.FAIL.getMsg());
	}

	/**
	 * 修改机构信息表+扩展信息，该方法适用于富盛
	 *
	 * @param orgExpandResultDto
	 * @return R
	 */
//	@Inner(value = false)
	@ApiOperation(value = "修改机构信息表+扩展信息", notes = "修改机构信息表+扩展信息")
	@SysLog("修改机构信息表")
	@PutMapping("/update")
	@PreAuthorize("@pms.hasPermission('core_coreorganinfo_edit')")
	public Rresult updateOrganAndExpand(@RequestBody OrgExpandResultDto orgExpandResultDto) {

		log.info("修改机构信息表+扩展信息,入参:{}", orgExpandResultDto);
		return organAndExpandManager.updateOrganAndExpand(orgExpandResultDto);
	}

	/**
	 * 新增机构信息表+扩展表信息，目前适用于富盛
	 *
	 * @param orgExpandResultDto
	 * @return R
	 */
//	@Inner(value = false)
	@ApiOperation(value = "新增机构信息表+扩展表信息，目前适用于富盛", notes = "新增机构信息表+扩展表信息，目前适用于富盛")
	@PostMapping("/add")
	@PreAuthorize("@pms.hasPermission('core_coreorganinfo_add')")
	public Rresult save(@RequestBody OrgExpandResultDto orgExpandResultDto) {
		log.info("新增机构信息表+扩展信息,入参:{}", orgExpandResultDto);
		return organAndExpandManager.addOrganAndExpandInfo(orgExpandResultDto);
	}

	/**
	 * 通过id删除机构信息表+资方计费规则，目前适用于富盛
	 *
	 * @param organId id
	 * @return R
	 */
//	@Inner(value = false)
	@ApiOperation(value = "通过id删除机构信息表+资方计费规则", notes = "通过id删除机构信息表")
	@DeleteMapping("/delete/{organId}")
	@PreAuthorize("@pms.hasPermission('core_coreorganinfo_del')")
	public Rresult removeOrganAndExpandById(@PathVariable String organId) {

		log.info("通过id删除机构信息表+资方计费规则,organId:{}",organId);
		return  organAndExpandManager.deleteFunderInfoAndExpand(organId);
	}

	@ApiOperation(value = "查询机构卡片信息（批量）", notes = "查询机构卡片信息（批量）")
	@PostMapping("/get/card/batch")
	@Inner(value = false)
	public Rresult<OrganCardQueryRespDto> getOrganCardBatch(@RequestBody OrganCardBatchQueryReqDto reqDto) {
		log.info("查询机构卡片信息（批量）:{}",reqDto);
		return coreOrganManager.getOrganCardBatch(reqDto);
	}

	@ApiOperation(value = "查询机构门店卡片信息", notes = "查询机构门店卡片信息")
	@PostMapping("/get/card/info")
	@Inner(value = false)
	public Rresult<OrganCardQueryRespDto> getOrganCard(@RequestBody OrganCardQueryReqDto reqDto) {
		log.info("查询机构门店卡片信息:{}",reqDto);
		return  coreOrganManager.getOrganCard(reqDto);
	}

}
