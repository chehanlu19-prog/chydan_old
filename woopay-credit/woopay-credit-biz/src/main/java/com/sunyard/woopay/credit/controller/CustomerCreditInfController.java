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
import com.sunyard.woopay.credit.entity.CustomerCreditInf;
import com.sunyard.woopay.credit.service.CustomerCreditInfService;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;


/**
 * 客户授信信息表
 *
 * @author pigx code generator
 * @date 2021-11-11 09:07:28
 */
@RestController
@AllArgsConstructor
@RequestMapping("/customercreditinf" )
@Api(value = "customercreditinf", tags = "客户授信信息表管理")
public class CustomerCreditInfController {

    private final  CustomerCreditInfService customerCreditInfService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param customerCreditInf 客户授信信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('credit_customercreditinf_view')" )
    public R getCustomerCreditInfPage(Page page, CustomerCreditInf customerCreditInf) {
        return R.ok(customerCreditInfService.page(page, Wrappers.query(customerCreditInf)));
    }


    /**
     * 通过id查询客户授信信息表
     * @param customerCrdId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{customerCrdId}" )
    @PreAuthorize("@pms.hasPermission('credit_customercreditinf_view')" )
    public R getById(@PathVariable("customerCrdId" ) String customerCrdId) {
        return R.ok(customerCreditInfService.getById(customerCrdId));
    }

    /**
     * 新增客户授信信息表
     * @param customerCreditInf 客户授信信息表
     * @return R
     */
    @ApiOperation(value = "新增客户授信信息表", notes = "新增客户授信信息表")
    @SysLog("新增客户授信信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('credit_customercreditinf_add')" )
    public R save(@RequestBody CustomerCreditInf customerCreditInf) {
        return R.ok(customerCreditInfService.save(customerCreditInf));
    }

    /**
     * 修改客户授信信息表
     * @param customerCreditInf 客户授信信息表
     * @return R
     */
    @ApiOperation(value = "修改客户授信信息表", notes = "修改客户授信信息表")
    @SysLog("修改客户授信信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('credit_customercreditinf_edit')" )
    public R updateById(@RequestBody CustomerCreditInf customerCreditInf) {
        return R.ok(customerCreditInfService.updateById(customerCreditInf));
    }

    /**
     * 通过id删除客户授信信息表
     * @param customerCrdId id
     * @return R
     */
    @ApiOperation(value = "通过id删除客户授信信息表", notes = "通过id删除客户授信信息表")
    @SysLog("通过id删除客户授信信息表" )
    @DeleteMapping("/{customerCrdId}" )
    @PreAuthorize("@pms.hasPermission('credit_customercreditinf_del')" )
    public R removeById(@PathVariable String customerCrdId) {
        return R.ok(customerCreditInfService.removeById(customerCrdId));
    }

}
