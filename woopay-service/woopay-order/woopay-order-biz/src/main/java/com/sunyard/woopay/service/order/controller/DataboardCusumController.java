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

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.data.entity.DataboardCusum;
import com.sunyard.woopay.service.order.dto.req.DataboradUpdateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.manager.DataboardManager;
import com.sunyard.woopay.service.order.service.DataboardCusumService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 累计看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/databoardcusum" )
@Api(value = "databoardcusum", tags = "累计看板管理")
@Slf4j
public class DataboardCusumController {

    private final DataboardCusumService databoardCusumService;
    @Autowired
    private DataboardManager databoardManager;

    /**
     * 分页查询
     * @param page 分页对象
     * @param databoardCusum 累计看板
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('generator_databoardcusum_view')" )
    public R getDataboardCusumPage(Page page, DataboardCusum databoardCusum) {
        return R.ok(databoardCusumService.page(page, Wrappers.query(databoardCusum)));
    }


    /**
     * 通过id查询累计看板
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_databoardcusum_view')" )
    public R getById(@PathVariable("id" ) Long id) {
        return R.ok(databoardCusumService.getById(id));
    }

    /**
     * 新增累计看板
     * @param databoardCusum 累计看板
     * @return R
     */
    @ApiOperation(value = "新增累计看板", notes = "新增累计看板")
    @SysLog("新增累计看板" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('generator_databoardcusum_add')" )
    public R save(@RequestBody DataboardCusum databoardCusum) {
        return R.ok(databoardCusumService.save(databoardCusum));
    }

    /**
     * 修改累计看板
     * @param databoardCusum 累计看板
     * @return R
     */
    @ApiOperation(value = "修改累计看板", notes = "修改累计看板")
    @SysLog("修改累计看板" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('generator_databoardcusum_edit')" )
    public R updateById(@RequestBody DataboardCusum databoardCusum) {
        return R.ok(databoardCusumService.updateById(databoardCusum));
    }

    /**
     * 通过id删除累计看板
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除累计看板", notes = "通过id删除累计看板")
    @SysLog("通过id删除累计看板" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('generator_databoardcusum_del')" )
    public R removeById(@PathVariable Long id) {
        return R.ok(databoardCusumService.removeById(id));
    }


    /**
     * 导出excel 表格
     * @param databoardCusum 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('generator_databoardcusum_export')" )
    public List<DataboardCusum> export(DataboardCusum databoardCusum) {
        return databoardCusumService.list(Wrappers.query(databoardCusum));
    }

	/**
	 * 保存或更新看板数据
	 */
	@Inner(value = false)
	@ApiOperation(value = "保存或更新看板数据", notes = "保存或更新看板数据")
	@PostMapping( value = "/saveOrUpdate" )
	public R saveOrUpdateDataBoard(@RequestBody DataboradUpdateReqDto req) {
		log.info("保存或更新看板数据请求参数:{}", JSON.toJSON(req));
		return databoardManager.saveOrUpdateDataBoard(req);
	}
}
