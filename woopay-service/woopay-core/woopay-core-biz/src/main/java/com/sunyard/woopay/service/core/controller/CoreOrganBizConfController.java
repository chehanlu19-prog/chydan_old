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
import com.sunyard.woopay.data.entity.CoreOrganBizConf;
import com.sunyard.woopay.service.core.service.CoreOrganBizConfService;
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
 * 机构业务配置
 *
 * @author pigx code generator
 * @date 2021-11-19 15:26:46
 */
@RestController
@AllArgsConstructor
@RequestMapping("/coreorganbizconf" )
@Api(value = "机构业务配置管理", tags = "内部接口-机构业务配置管理")
public class CoreOrganBizConfController {

    private final  CoreOrganBizConfService coreOrganBizConfService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param coreOrganBizConf 机构业务配置
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('core_coreorganbizconf_view')" )
    public R getCoreOrganBizConfPage(Page page, CoreOrganBizConf coreOrganBizConf) {

        return R.ok(coreOrganBizConfService.page(page, Wrappers.query(coreOrganBizConf).eq("deleted_flag","0").orderByDesc("id")));
    }


    /**
     * 通过id查询机构业务配置
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('core_coreorganbizconf_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(coreOrganBizConfService.getById(id));
    }

    /**
     * 新增机构业务配置
     * @param coreOrganBizConf 机构业务配置
     * @return R
     */
    @ApiOperation(value = "新增机构业务配置", notes = "新增机构业务配置")
    @SysLog("新增机构业务配置" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('core_coreorganbizconf_add')" )
    public R save(@RequestBody CoreOrganBizConf coreOrganBizConf) {
        return coreOrganBizConfService.saveInfo(coreOrganBizConf);
    }

    /**
     * 修改机构业务配置
     * @param coreOrganBizConf 机构业务配置
     * @return R
     */
    @ApiOperation(value = "修改机构业务配置", notes = "修改机构业务配置")
    @SysLog("修改机构业务配置" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('core_coreorganbizconf_edit')" )
    public R updateById(@RequestBody CoreOrganBizConf coreOrganBizConf) {
        return R.ok(coreOrganBizConfService.updateInfo(coreOrganBizConf));
    }

    /**
     * 通过id删除机构业务配置
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除机构业务配置", notes = "通过id删除机构业务配置")
    @SysLog("通过id删除机构业务配置" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('core_coreorganbizconf_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(coreOrganBizConfService.deleteById(id));
    }

	/**
	 * 通过id删除机构业务配置
	 * @param id id
	 * @return R
	 */
	@SysLog("校验配置是否已存在" )
	@GetMapping("/repeat" )
	@PreAuthorize("@pms.hasPermission('core_coreorganbizconf_del')" )
	public R checkConfRepeat(@PathVariable String id) {
		return R.ok(coreOrganBizConfService.deleteById(id));
	}

}
