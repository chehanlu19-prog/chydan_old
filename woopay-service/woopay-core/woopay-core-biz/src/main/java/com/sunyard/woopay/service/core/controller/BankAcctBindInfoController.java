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
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.service.core.dto.req.BankAcctBindReqDto;
import com.sunyard.woopay.service.core.manager.BankAcctBindInfoManager;
import com.sunyard.woopay.service.core.service.BankAcctBindInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 银行账户绑定信息表
 *
 * @author pigx code generator
 * @date 2022-01-18 19:23:37
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/bankacctbindinfo")
@Api(value = "bankacctbindinfo", tags = "银行账户绑定信息表管理")
public class BankAcctBindInfoController {

    private final BankAcctBindInfoService bankAcctBindInfoService;

    @Autowired
    private BankAcctBindInfoManager bankAcctBindInfoManager;

    /**
     * 分页查询
     *
     * @param page             分页对象
     * @param bankAcctBindInfo 银行账户绑定信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    @PreAuthorize("@pms.hasPermission('data_bankacctbindinfo_view')")
    public R getBankAcctBindInfoPage(Page page, BankAcctBindInfo bankAcctBindInfo) {
        return R.ok(bankAcctBindInfoService.page(page, Wrappers.query(bankAcctBindInfo)));
    }


    /**
     * 通过id查询银行账户绑定信息表
     *
     * @param bindLogId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{bindLogId}")
    @PreAuthorize("@pms.hasPermission('data_bankacctbindinfo_view')")
    public R getById(@PathVariable("bindLogId") String bindLogId) {
        return R.ok(bankAcctBindInfoService.getById(bindLogId));
    }

    /**
     * 新增银行账户绑定信息表
     *
     * @param bankAcctBindInfo 银行账户绑定信息表
     * @return R
     */
    @ApiOperation(value = "新增银行账户绑定信息表", notes = "新增银行账户绑定信息表")
    @SysLog("新增银行账户绑定信息表")
    @PostMapping
    @PreAuthorize("@pms.hasPermission('data_bankacctbindinfo_add')")
    public R save(@RequestBody BankAcctBindInfo bankAcctBindInfo) {
        return R.ok(bankAcctBindInfoService.save(bankAcctBindInfo));
    }

    /**
     * 修改银行账户绑定信息表
     *
     * @param bankAcctBindInfo 银行账户绑定信息表
     * @return R
     */
    @ApiOperation(value = "修改银行账户绑定信息表", notes = "修改银行账户绑定信息表")
    @SysLog("修改银行账户绑定信息表")
    @PutMapping
    @PreAuthorize("@pms.hasPermission('data_bankacctbindinfo_edit')")
    public R updateById(@RequestBody BankAcctBindInfo bankAcctBindInfo) {
        return R.ok(bankAcctBindInfoService.updateById(bankAcctBindInfo));
    }

    /**
     * 通过id删除银行账户绑定信息表
     *
     * @param bindLogId id
     * @return R
     */
    @ApiOperation(value = "通过id删除银行账户绑定信息表", notes = "通过id删除银行账户绑定信息表")
    @SysLog("通过id删除银行账户绑定信息表")
    @DeleteMapping("/{bindLogId}")
    @PreAuthorize("@pms.hasPermission('data_bankacctbindinfo_del')")
    public R removeById(@PathVariable String bindLogId) {
        return R.ok(bankAcctBindInfoService.removeById(bindLogId));
    }


    /**
     * 导出excel 表格
     *
     * @param bankAcctBindInfo 查询条件
     * @return excel 文件流
     */
    @ResponseExcel
    @GetMapping("/export")
    @PreAuthorize("@pms.hasPermission('data_bankacctbindinfo_export')")
    public List<BankAcctBindInfo> export(BankAcctBindInfo bankAcctBindInfo) {
        return bankAcctBindInfoService.list(Wrappers.query(bankAcctBindInfo));
    }

    /**
     * 查询商户提现绑卡列表
     *
     * @param bankAcctBindDto 银行账户绑定信息表
     * @return
     */
    @ApiOperation(value = "查询机构提现绑卡列表", notes = "查询商户提现绑卡列表")
//    @Inner(false)
    @PostMapping("/selectOrganWithdraw")
    public R selectOrganWithdraw(@RequestBody BankAcctBindReqDto bankAcctBindDto) {
        return R.ok(bankAcctBindInfoManager.selectOrganWithdraw(bankAcctBindDto));
    }


    /**
     * 通过id查询银行账户绑定信息表
     *
     * @param bindLogId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @Inner(false)
    @PostMapping("/queryById")
    public R<BankAcctBindInfo> queryById(@RequestParam("bindLogId") String bindLogId) {
        return R.ok(bankAcctBindInfoService.getById(bindLogId));
    }

}
