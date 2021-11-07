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

package com.sunyard.woopay.service.payment.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.service.payment.entity.BizSysSecretKeyConf;
import com.sunyard.woopay.service.payment.service.BizSysSecretKeyConfService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 业务系统证书密钥配置表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:35
 */
@RestController
@AllArgsConstructor
@RequestMapping("/bizsyssecretkeyconf" )
@Api(value = "bizsyssecretkeyconf", tags = "业务系统证书密钥配置表管理")
public class BizSysSecretKeyConfController {

    private final BizSysSecretKeyConfService bizSysSecretKeyConfService;

    /**
     * 分页查询
     * @param bizSysSecretKeyConf 业务系统证书密钥配置表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('base_bizsyssecretkeyconf_view')" )
    public R getBizSysSecretKeyConfPage(BizSysSecretKeyConf bizSysSecretKeyConf) {
		System.out.println(bizSysSecretKeyConf.getBizSysId());
        return R.ok(bizSysSecretKeyConfService.getOne(Wrappers.query(bizSysSecretKeyConf).eq("biz_sys_id", bizSysSecretKeyConf.getBizSysId())));
    }


    /**
     * 通过id查询业务系统证书密钥配置表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizsyssecretkeyconf_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(bizSysSecretKeyConfService.getById(id));
    }

    /**
     * 新增业务系统证书密钥配置表
     * @param bizSysSecretKeyConf 业务系统证书密钥配置表
     * @return R
     */
    @ApiOperation(value = "新增业务系统证书密钥配置表", notes = "新增业务系统证书密钥配置表")
    @SysLog("新增业务系统证书密钥配置表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('base_bizsyssecretkeyconf_add')" )
    public R save(@RequestBody BizSysSecretKeyConf bizSysSecretKeyConf) {
        return R.ok(bizSysSecretKeyConfService.save(bizSysSecretKeyConf));
    }

    /**
     * 修改业务系统证书密钥配置表
     * @param bizSysSecretKeyConf 业务系统证书密钥配置表
     * @return R
     */
    @ApiOperation(value = "修改业务系统证书密钥配置表", notes = "修改业务系统证书密钥配置表")
    @SysLog("修改业务系统证书密钥配置表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('base_bizsyssecretkeyconf_edit')" )
    public R updateById(@RequestBody BizSysSecretKeyConf bizSysSecretKeyConf) {
        return R.ok(bizSysSecretKeyConfService.updateById(bizSysSecretKeyConf));
    }

    /**
     * 通过id删除业务系统证书密钥配置表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除业务系统证书密钥配置表", notes = "通过id删除业务系统证书密钥配置表")
    @SysLog("通过id删除业务系统证书密钥配置表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('base_bizsyssecretkeyconf_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(bizSysSecretKeyConfService.removeById(id));
    }

	/**
	 * 重新生成密钥
	 * @param bizSysId
	 * @param signType
	 * @return
	 */
	@ApiOperation(value = "重新生成密钥", notes = "重新生成密钥")
	@SysLog("重新生成密钥" )
	@PutMapping("/remake")
	public R remakeKey(@RequestBody BizSysSecretKeyConf bizSysSecretKeyConf) {
		return R.ok(bizSysSecretKeyConfService.remakeKey(bizSysSecretKeyConf.getBizSysId(), bizSysSecretKeyConf.getSignType()));
	}



}
