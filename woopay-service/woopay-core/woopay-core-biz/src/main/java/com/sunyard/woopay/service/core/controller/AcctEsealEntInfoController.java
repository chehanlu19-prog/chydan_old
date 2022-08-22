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

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.core.dto.req.EntEsealQueryReqDto;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.data.entity.AcctEsealEntInfo;
import com.sunyard.woopay.service.core.manager.EntEsealManager;
import com.sunyard.woopay.service.core.service.AcctEsealEntInfoService;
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
 * 企业电子签章信息表
 *
 * @author pigx code generator
 * @date 2022-03-28 17:34:33
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/acctesealentinfo" )
@Api(value = "acctesealentinfo", tags = "企业电子签章信息表管理")
public class AcctEsealEntInfoController {

    private final AcctEsealEntInfoService acctEsealEntInfoService;

    @Autowired
    private EntEsealManager esealManager;
    /**
     * 分页查询
     * @param page 分页对象
     * @param acctEsealEntInfo 企业电子签章信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_acctesealentinfo_view')" )
    public R getAcctEsealEntInfoPage(Page page, AcctEsealEntInfo acctEsealEntInfo) {
        return R.ok(acctEsealEntInfoService.page(page, Wrappers.query(acctEsealEntInfo)));
    }


    /**
     * 通过id查询企业电子签章信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_acctesealentinfo_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(acctEsealEntInfoService.getById(id));
    }

    /**
     * 新增企业电子签章信息表
     * @param acctEsealEntInfo 企业电子签章信息表
     * @return R
     */
    @ApiOperation(value = "新增企业电子签章信息表", notes = "新增企业电子签章信息表")
    @SysLog("新增企业电子签章信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_acctesealentinfo_add')" )
    public R save(@RequestBody AcctEsealEntInfo acctEsealEntInfo) {
        return R.ok(acctEsealEntInfoService.save(acctEsealEntInfo));
    }

    /**
     * 修改企业电子签章信息表
     * @param acctEsealEntInfo 企业电子签章信息表
     * @return R
     */
    @ApiOperation(value = "修改企业电子签章信息表", notes = "修改企业电子签章信息表")
    @SysLog("修改企业电子签章信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_acctesealentinfo_edit')" )
    public R updateById(@RequestBody AcctEsealEntInfo acctEsealEntInfo) {
        return R.ok(acctEsealEntInfoService.updateById(acctEsealEntInfo));
    }

    /**
     * 通过id删除企业电子签章信息表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除企业电子签章信息表", notes = "通过id删除企业电子签章信息表")
    @SysLog("通过id删除企业电子签章信息表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_acctesealentinfo_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(acctEsealEntInfoService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param acctEsealEntInfo 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_acctesealentinfo_export')" )
    public List<AcctEsealEntInfo> export(AcctEsealEntInfo acctEsealEntInfo) {
        return acctEsealEntInfoService.list(Wrappers.query(acctEsealEntInfo));
    }

	/**
	 * 查询企业签章信息
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "查询企业签章信息", notes = "查询企业签章信息")
	@PostMapping( value = "/query" )
	@ParamVerify
	public R entEsealQuery(@RequestBody EntEsealQueryReqDto reqDto) {
		log.info("查询企业签章信息请求参数:{}", JSON.toJSON(reqDto));
		return esealManager.entEsealQuery(reqDto);
	}

	/**
	 * 查询所有未下载签章图片的企业信息
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "查询所有未下载签章图片的企业信息", notes = "查询所有未下载签章图片的企业信息")
	@PostMapping( value = "/query/undownload" )
	@ParamVerify
	public R<List<AcctEsealEntInfo>> unDownloadEnt() {
		log.info("查询所有未下载签章图片的企业信息");
		return R.ok(acctEsealEntInfoService.unDownloadEnt());
	}

	/**
	 * 批量更新企业签章信息
	 */
	@Inner(value = false)
	@ApiOperation(value = "批量更新企业签章信息", notes = "批量更新企业签章信息")
	@PostMapping( value = "/update/batch" )
	@ParamVerify
	public R updateBatch(@RequestBody List<AcctEsealEntInfo> list) {
		log.info("批量更新企业签章信息");
		return R.ok(acctEsealEntInfoService.updateBatchById(list));
	}

	/**
	 * 更新企业签章信息
	 */
	@Inner(value = false)
	@ApiOperation(value = "更新企业签章信息", notes = "更新企业签章信息")
	@PostMapping( value = "/update" )
	@ParamVerify
	public R updateEntEseal(@RequestBody AcctEsealEntInfo reqDto) {
		log.info("更新企业签章信息");
		Boolean flag = acctEsealEntInfoService.updateEntEseal(reqDto);
		if(!flag){
			return R.failed();
		}
		return R.ok();
	}

	/**
	 * 下载企业签章
	 */
	@Inner(value = false)
	@ApiOperation(value = "下载企业签章", notes = "下载企业签章")
	@PostMapping( value = "/eseal/download" )
	@ParamVerify
	public void downloadEntEseal(@RequestBody AcctEsealEntInfo reqDto, HttpServletResponse httpResponse) {
		log.info("下载企业签章");
		esealManager.downloadEntEseal(reqDto.getUserId(),httpResponse);
	}
}
