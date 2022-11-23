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
import com.sunyard.woopay.data.entity.CoreAcqRoute;
import com.sunyard.woopay.service.core.service.CoreAcqRouteService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
 * 收单路由
 *
 * @author pigx code generator
 * @date 2021-11-19 16:30:57
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/coreacqroute" )
@Api(value = "收单路由管理", tags = "内部接口-收单路由管理")
public class CoreAcqRouteController {

    private final  CoreAcqRouteService coreAcqRouteService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param coreAcqRoute 收单路由
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('core_coreacqroute_view')" )
    public R getCoreAcqRoutePage(Page page, CoreAcqRoute coreAcqRoute) {
        return R.ok(coreAcqRouteService.page(page, Wrappers.query(coreAcqRoute).eq("deleted_flag","0").orderByDesc("created_time")));
    }


    /**
     * 通过id查询收单路由
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询 ")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('core_coreacqroute_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(coreAcqRouteService.getById(id));
    }

    /**
     * 新增收单路由
     * @param coreAcqRoute 收单路由
     * @return R
     */
    @ApiOperation(value = "新增收单路由", notes = "新增收单路由")
    @SysLog("新增收单路由" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('core_coreacqroute_add')" )
    public R save(@RequestBody CoreAcqRoute coreAcqRoute) {
		log.info("新增收单路由请求参数：{}", coreAcqRoute);
        return coreAcqRouteService.saveInfo(coreAcqRoute);
    }

    /**
     * 修改收单路由
     * @param coreAcqRoute 收单路由
     * @return R
     */
    @ApiOperation(value = "修改收单路由", notes = "修改收单路由")
    @SysLog("修改收单路由" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('core_coreacqroute_edit')" )
    public R updateById(@RequestBody CoreAcqRoute coreAcqRoute) {
        return R.ok(coreAcqRouteService.updateInfo(coreAcqRoute));
    }

    /**
     * 通过id删除收单路由
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除收单路由", notes = "通过id删除收单路由")
    @SysLog("通过id删除收单路由" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('core_coreacqroute_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(coreAcqRouteService.deleteInfo(id));
    }

	/**
	 *	校验是否有已经存在的路由
	 * @param coreAcqRoute
	 * @return
	 */
	@PostMapping("/checkRoute")
	public R checkRoute(@RequestBody CoreAcqRoute coreAcqRoute){
		return R.ok(coreAcqRouteService.checkRoute(coreAcqRoute));
	}

}
