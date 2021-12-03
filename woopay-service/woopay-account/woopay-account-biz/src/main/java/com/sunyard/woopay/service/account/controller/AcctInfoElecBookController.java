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

package com.sunyard.woopay.service.account.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.service.account.dto.req.ElecBookBatchQueryReqDto;
import com.sunyard.woopay.service.account.dto.req.ElecBookCreateReqDto;
import com.sunyard.woopay.service.account.manager.ElecBookManager;
import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 电子账簿信息表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@RestController
@AllArgsConstructor
@RequestMapping("/acctinfoelecbook" )
@Api(value = "acctinfoelecbook", tags = "电子账簿信息表管理")
public class AcctInfoElecBookController {

    private final  AcctInfoElecBookService acctInfoElecBookService;

    @Autowired
    private ElecBookManager elecBookManager;

    /**
     * 分页查询
     * @param page 分页对象
     * @param acctInfoElecBook 电子账簿信息表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('account_acctinfoelecbook_view')" )
    public R getAcctInfoElecBookPage(Page page, AcctInfoElecBook acctInfoElecBook) {
        return R.ok(acctInfoElecBookService.page(page, Wrappers.query(acctInfoElecBook)));
    }

    /**
     * 通过id查询电子账簿信息表
     * @param bookNo id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{bookNo}" )
    @PreAuthorize("@pms.hasPermission('account_acctinfoelecbook_view')" )
    public R getById(@PathVariable("bookNo" ) String bookNo) {
        return R.ok(acctInfoElecBookService.getById(bookNo));
    }

    /**
     * 新增电子账簿信息表
     * @param acctInfoElecBook 电子账簿信息表
     * @return R
     */
    @ApiOperation(value = "新增电子账簿信息表", notes = "新增电子账簿信息表")
    @SysLog("新增电子账簿信息表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('account_acctinfoelecbook_add')" )
    public R save(@RequestBody AcctInfoElecBook acctInfoElecBook) {
        return R.ok(acctInfoElecBookService.save(acctInfoElecBook));
    }

    /**
     * 修改电子账簿信息表
     * @param acctInfoElecBook 电子账簿信息表
     * @return R
     */
    @ApiOperation(value = "修改电子账簿信息表", notes = "修改电子账簿信息表")
    @SysLog("修改电子账簿信息表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('account_acctinfoelecbook_edit')" )
    public R updateById(@RequestBody AcctInfoElecBook acctInfoElecBook) {
        return R.ok(acctInfoElecBookService.updateById(acctInfoElecBook));
    }

    /**
     * 通过id删除电子账簿信息表
     * @param bookNo id
     * @return R
     */
    @ApiOperation(value = "通过id删除电子账簿信息表", notes = "通过id删除电子账簿信息表")
    @SysLog("通过id删除电子账簿信息表" )
    @DeleteMapping("/{bookNo}" )
    @PreAuthorize("@pms.hasPermission('account_acctinfoelecbook_del')" )
    public R removeById(@PathVariable String bookNo) {
        return R.ok(acctInfoElecBookService.removeById(bookNo));
    }

    /**
     * 查询电子账簿
     * @param elecBookBatchQueryReqDto
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "查询电子账簿", notes = "查询电子账簿")
    @PostMapping("/query" )
    public R queryElecBook(@RequestBody ElecBookBatchQueryReqDto elecBookBatchQueryReqDto) {
        return elecBookManager.queryElecBook(elecBookBatchQueryReqDto);
    }

    /**
     * 根据账簿号，查询电子账簿
     * @param bookNo
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "根据账簿号，查询电子账簿", notes = "根据账簿号，查询电子账簿")
    @RequestMapping("/query/bookNo" )
    public R queryByBookNo(@RequestParam("bookNo") String bookNo) {
        return elecBookManager.queryByBookNo(bookNo);
    }

    /**
     * 电子账簿创建
     * @param elecBookCreateReqDto
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "电子账簿创建", notes = "电子账簿创建")
    @RequestMapping("/create" )
    public R queryByBookNo(@RequestBody ElecBookCreateReqDto elecBookCreateReqDto) {
        return elecBookManager.createElecBook(elecBookCreateReqDto);
    }
}
