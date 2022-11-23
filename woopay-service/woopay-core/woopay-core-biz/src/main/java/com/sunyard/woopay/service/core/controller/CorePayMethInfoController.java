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
import com.sunyard.woopay.data.entity.CorePayMethInfo;
import com.sunyard.woopay.service.core.service.CorePayMethInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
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
 * 支付方式
 *
 * @author pigx code generator
 * @date 2021-11-19 15:26:50
 */
@RestController
@AllArgsConstructor
@RequestMapping("/corepaymethinfo" )
@Api(value = "支付方式管理", tags = "内部接口-支付方式管理")
public class CorePayMethInfoController {

    private final  CorePayMethInfoService corePayMethInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param corePayMethInfo 支付方式
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('core_corepaymethinfo_view')" )
    public R getCorePayMethInfoPage(Page page, CorePayMethInfo corePayMethInfo) {
		corePayMethInfo.setDeletedFlag("0");
        return R.ok(corePayMethInfoService.page(page, Wrappers.query(corePayMethInfo).orderByDesc("pay_meth_id")));
    }


    /**
     * 通过id查询支付方式
     * @param payMethId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{payMethId}" )
    @PreAuthorize("@pms.hasPermission('core_corepaymethinfo_view')" )
    public R getById(@PathVariable("payMethId" ) String payMethId) {

        return R.ok(corePayMethInfoService.getById(payMethId));
    }

    /**
     * 新增支付方式
     * @param corePayMethInfo 支付方式
     * @return R
     */
    @ApiOperation(value = "新增支付方式", notes = "新增支付方式")
    @SysLog("新增支付方式" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('core_corepaymethinfo_add')" )
    public R save(@RequestBody CorePayMethInfo corePayMethInfo) {
        return corePayMethInfoService.saveInfo(corePayMethInfo);
    }

    /**
     * 修改支付方式
     * @param corePayMethInfo 支付方式
     * @return R
     */
    @ApiOperation(value = "修改支付方式", notes = "修改支付方式")
    @SysLog("修改支付方式" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('core_corepaymethinfo_edit')" )
    public R updateById(@RequestBody CorePayMethInfo corePayMethInfo) {
        return R.ok(corePayMethInfoService.updateInfo(corePayMethInfo));
    }

    /**
     * 通过id删除支付方式
     * @param payMethId id
     * @return R
     */
    @ApiOperation(value = "通过id删除支付方式", notes = "通过id删除支付方式")
    @SysLog("通过id删除支付方式" )
    @DeleteMapping("/{payMethId}" )
    @PreAuthorize("@pms.hasPermission('core_corepaymethinfo_del')" )
    public R removeById(@PathVariable String payMethId) {
        return R.ok(corePayMethInfoService.deleteInfo(payMethId));
    }

	/**
	 * 校验支付方式名称不可重复
	 * @param corePayMethInfo
	 * @return
	 */
	@PostMapping("/checkName/check")
	public R checkName(@RequestBody CorePayMethInfo corePayMethInfo){
		return R.ok(corePayMethInfoService.checkName(corePayMethInfo));
	}


	/**
	 * 获取支付方式下拉列表数据
	 *
	 * @return R
	 */
	@SysLog("获取支付方式下拉列表数据")
	@GetMapping("/info/selectDic")
	public R selectDic() {
		return R.ok(corePayMethInfoService.selectDic());
	}
}
