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
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.oss.service.OssTemplate;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.CoreAcqGalleryInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.service.core.service.CoreAcqGalleryInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.apache.commons.io.filefilter.FalseFileFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 收单通道信息
 *
 * @author pigx code generator
 * @date 2021-11-19 16:29:27
 */
@RestController
@AllArgsConstructor
@RequestMapping("/coreacqgalleryinfo")
@Api(value = "coreacqgalleryinfo", tags = "收单通道信息管理")
public class CoreAcqGalleryInfoController {

    private final CoreAcqGalleryInfoService coreAcqGalleryInfoService;

    private final OssService ossService;

    @Inner(value = false)
    @GetMapping("/test")
    public void test() {
        boolean result = ossService.upload("testFile", "12312432122134");
        System.out.println("result:" + result);
    }

    /**
     * 分页查询
     *
     * @param page               分页对象
     * @param coreAcqGalleryInfo 收单通道信息
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    @PreAuthorize("@pms.hasPermission('core_coreacqgalleryinfo_view')")
    public R getCoreAcqGalleryInfoPage(Page page, CoreAcqGalleryInfo coreAcqGalleryInfo) {
        return R.ok(coreAcqGalleryInfoService.pageInfo(page, coreAcqGalleryInfo));
    }


    /**
     * 通过id查询收单通道信息
     *
     * @param galleryId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{galleryId}")
    @PreAuthorize("@pms.hasPermission('core_coreacqgalleryinfo_view')")
    public R getById(@PathVariable("galleryId") String galleryId) {
        return R.ok(coreAcqGalleryInfoService.getById(galleryId));
    }

    /**
     * 新增收单通道信息
     *
     * @param coreAcqGalleryInfo 收单通道信息
     * @return R
     */
    @ApiOperation(value = "新增收单通道信息", notes = "新增收单通道信息")
    @SysLog("新增收单通道信息")
    @PostMapping
    @PreAuthorize("@pms.hasPermission('core_coreacqgalleryinfo_add')")
    public R save(@RequestBody CoreAcqGalleryInfo coreAcqGalleryInfo) {
        return R.ok(coreAcqGalleryInfoService.saveInfo(coreAcqGalleryInfo));
    }

    /**
     * 修改收单通道信息
     *
     * @param coreAcqGalleryInfo 收单通道信息
     * @return R
     */
    @ApiOperation(value = "修改收单通道信息", notes = "修改收单通道信息")
    @SysLog("修改收单通道信息")
    @PutMapping
    @PreAuthorize("@pms.hasPermission('core_coreacqgalleryinfo_edit')")
    public R updateById(@RequestBody CoreAcqGalleryInfo coreAcqGalleryInfo) {
        return R.ok(coreAcqGalleryInfoService.updateInfo(coreAcqGalleryInfo));
    }

    /**
     * 通过id删除收单通道信息
     *
     * @param galleryId id
     * @return R
     */
    @ApiOperation(value = "通过id删除收单通道信息", notes = "通过id删除收单通道信息")
    @SysLog("通过id删除收单通道信息")
    @DeleteMapping("/{galleryId}")
    @PreAuthorize("@pms.hasPermission('core_coreacqgalleryinfo_del')")
    public R removeById(@PathVariable String galleryId) {
        return R.ok(coreAcqGalleryInfoService.deleteInfo(galleryId));
    }


	/**
	 * 校验通道名称不可重复
	 * @param coreAcqGalleryInfo
	 * @return
	 */
	@PostMapping("/checkName/check")
	public R checkName(@RequestBody CoreAcqGalleryInfo coreAcqGalleryInfo){
		return R.ok(coreAcqGalleryInfoService.checkName(coreAcqGalleryInfo));
	}

	/**
	 * 获取收单通道下拉列表数据
	 *
	 * @return R
	 */
	@SysLog("通过id删除收单通道信息")
	@GetMapping("/info/selectDic")
	public R selectDic() {
		return R.ok(coreAcqGalleryInfoService.selectDic());
	}

}
