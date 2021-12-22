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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.annotation.Validated;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.credit.dto.req.CrIouInfoReqDto;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 借据信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:25
 */
@RestController
@AllArgsConstructor
@RequestMapping("/criouinfo" )
@Api(value = "criouinfo", tags = "借据信息表管理")
public class CrIouInfoController {

    private final  CrIouInfoService crIouInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param crIouInfo 借据信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('credit_criouinfo_view')" )
    public R getCrIouInfoPage(Page page, CrIouInfoReqDto crIouInfo) {
		crIouInfo.setDeleteFlag("0");
        return R.ok(crIouInfoService.queryPage(page, crIouInfo));
    }


    /**
     * 通过id查询借据信息表
     * @param iouId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{iouId}" )
    @PreAuthorize("@pms.hasPermission('credit_criouinfo_view')" )
    public R getById(@PathVariable("iouId" ) String iouId) {
        return R.ok(crIouInfoService.getById(iouId));
    }

    /**
     * 新增借据信息表
     * @param crIouInfo 借据信息表
     * @return R
     */
    @ApiOperation(value = "新增借据信息表", notes = "新增借据信息表")
    @SysLog("新增借据信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('credit_criouinfo_add')" )
    public R save(@Validated @RequestBody CrIouInfo crIouInfo) {
		boolean info = crIouInfoService.save(crIouInfo);
		if (info) {
			return R.ok(null,"新增借据信息成功");
		}else {
			return R.failed("添加失败");
		}
    }

    /**
     * 修改借据信息表
     * @param crIouInfo 借据信息表
     * @return R
     */
    @ApiOperation(value = "修改借据信息表", notes = "修改借据信息表")
    @SysLog("修改借据信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('credit_criouinfo_edit')" )
    public R updateById(@Validated @RequestBody CrIouInfo crIouInfo) {
		boolean info = crIouInfoService.updateById(crIouInfo);
		if (info) {
			return R.ok(null,"修改借据信息成功");
		}else {
			return R.failed("修改失败");
		}
    }

    /**
     * 通过id删除借据信息表
     * @param iouId id
     * @return R
     */
    @ApiOperation(value = "通过id删除借据信息表", notes = "通过id删除借据信息表")
    @SysLog("通过id删除借据信息表" )
    @DeleteMapping("/{iouId}" )
    @PreAuthorize("@pms.hasPermission('credit_criouinfo_del')" )
    public R removeById(@PathVariable String iouId) {
		boolean info = crIouInfoService.removeById(iouId);
		if (info) {
			return R.ok(null,"删除借据信息成功");
		}else {
			return R.failed("删除失败");
		}
    }

}
