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
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.data.entity.CoreOrganKeyConf;
import com.sunyard.woopay.service.core.service.CoreOrganKeyConfService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 机构密钥配置表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:47
 */
@RestController
@AllArgsConstructor
@RequestMapping("/coreorgankeyconf" )
@Api(value = "机构密钥配置表管理", tags = "内部接口-机构密钥配置表管理")
public class CoreOrganKeyConfController {

    private final  CoreOrganKeyConfService coreOrganKeyConfService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param coreOrganKeyConf 机构密钥配置表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('core_coreorgankeyconf_view')" )
    public R getCoreOrganKeyConfPage(Page page, CoreOrganKeyConf coreOrganKeyConf) {
		coreOrganKeyConf.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
        return R.ok(coreOrganKeyConfService.page(page, Wrappers.query(coreOrganKeyConf)));
    }


    /**
     * 通过id查询机构密钥配置表
     * @param confId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{confId}" )
    @PreAuthorize("@pms.hasPermission('core_coreorgankeyconf_view')" )
    public R getById(@PathVariable("confId" ) String confId) {
        return R.ok(coreOrganKeyConfService.getById(confId));
    }

    /**
     * 新增机构密钥配置表
     * @param coreOrganKeyConf 机构密钥配置表
     * @return R
     */
    @ApiOperation(value = "新增机构密钥配置表", notes = "新增机构密钥配置表")
    @SysLog("新增机构密钥配置表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('core_coreorgankeyconf_add')" )
    public R save(@RequestBody CoreOrganKeyConf coreOrganKeyConf) {
		ParamValidateUtils.validate(coreOrganKeyConf);
		return coreOrganKeyConfService.saveInfo(coreOrganKeyConf);
    }

    /**
     * 修改机构密钥配置表
     * @param coreOrganKeyConf 机构密钥配置表
     * @return R
     */
    @ApiOperation(value = "修改机构密钥配置表", notes = "修改机构密钥配置表")
    @SysLog("修改机构密钥配置表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('core_coreorgankeyconf_edit')" )
    public R updateById(@RequestBody CoreOrganKeyConf coreOrganKeyConf) {
		ParamValidateUtils.validate(coreOrganKeyConf);
		Boolean result = coreOrganKeyConfService.updateInfo(coreOrganKeyConf);
		if(result){
			return R.ok(null,"修改成功");
		}else {
			return R.failed("修改失败");
		}
    }

    /**
     * 通过id删除机构密钥配置表
     * @param confId id
     * @return R
     */
    @ApiOperation(value = "通过id删除机构密钥配置表", notes = "通过id删除机构密钥配置表")
    @SysLog("通过id删除机构密钥配置表" )
    @DeleteMapping("/{confId}" )
    @PreAuthorize("@pms.hasPermission('core_coreorgankeyconf_del')" )
    public R removeById(@PathVariable String confId) {
		Boolean info = coreOrganKeyConfService.deleteInfo(confId);
		if(info){
			return R.ok(null,"删除成功");
		}else {
			return R.failed("删除失败");
		}
    }

}
