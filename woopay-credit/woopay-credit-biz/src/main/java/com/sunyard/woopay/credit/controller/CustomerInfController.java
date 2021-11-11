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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.credit.entity.CustomerInf;
import com.sunyard.woopay.credit.service.CustomerInfService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 客户基本信息表
 *
 * @author pigx code generator
 * @date 2021-11-11 09:07:30
 */
@RestController
@AllArgsConstructor
@RequestMapping("/customerinf" )
@Api(value = "customerinf", tags = "客户基本信息表管理")
public class CustomerInfController {

    private final  CustomerInfService customerInfService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param customerInf 客户基本信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('credit_customerinf_view')" )
    public R getCustomerInfPage(Page page, CustomerInf customerInf) {
        return R.ok(customerInfService.page(page, Wrappers.query(customerInf)));
    }


    /**
     * 通过id查询客户基本信息表
     * @param customerId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{customerId}" )
    @PreAuthorize("@pms.hasPermission('credit_customerinf_view')" )
    public R getById(@PathVariable("customerId" ) String customerId) {
        return R.ok(customerInfService.getById(customerId));
    }

    /**
     * 新增客户基本信息表
     * @param customerInf 客户基本信息表
     * @return R
     */
    @ApiOperation(value = "新增客户基本信息表", notes = "新增客户基本信息表")
    @SysLog("新增客户基本信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('credit_customerinf_add')" )
    public R save(@RequestBody CustomerInf customerInf) {
        return R.ok(customerInfService.save(customerInf));
    }

    /**
     * 修改客户基本信息表
     * @param customerInf 客户基本信息表
     * @return R
     */
    @ApiOperation(value = "修改客户基本信息表", notes = "修改客户基本信息表")
    @SysLog("修改客户基本信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('credit_customerinf_edit')" )
    public R updateById(@RequestBody CustomerInf customerInf) {
        return R.ok(customerInfService.updateById(customerInf));
    }

    /**
     * 通过id删除客户基本信息表
     * @param customerId id
     * @return R
     */
    @ApiOperation(value = "通过id删除客户基本信息表", notes = "通过id删除客户基本信息表")
    @SysLog("通过id删除客户基本信息表" )
    @DeleteMapping("/{customerId}" )
    @PreAuthorize("@pms.hasPermission('credit_customerinf_del')" )
    public R removeById(@PathVariable String customerId) {
        return R.ok(customerInfService.removeById(customerId));
    }

}
