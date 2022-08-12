///*
// *    Copyright (c) 2018-2025, woopay All rights reserved.
// *
// * Redistribution and use in source and binary forms, with or without
// * modification, are permitted provided that the following conditions are met:
// *
// * Redistributions of source code must retain the above copyright notice,
// * this list of conditions and the following disclaimer.
// * Redistributions in binary form must reproduce the above copyright
// * notice, this list of conditions and the following disclaimer in the
// * documentation and/or other materials provided with the distribution.
// * Neither the name of the pig4cloud.com developer nor the names of its
// * contributors may be used to endorse or promote products derived from
// * this software without specific prior written permission.
// * Author: woopay
// */
//
//package com.sunyard.woopay.service.account.controller;
//
//import com.baomidou.mybatisplus.core.toolkit.Wrappers;
//import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
//import com.sunyard.woopay.common.core.util.R;
//import com.sunyard.woopay.common.core.util.Rresult;
//import com.sunyard.woopay.common.log.annotation.SysLog;
//import com.sunyard.woopay.common.security.annotation.Inner;
//import com.sunyard.woopay.data.entity.AcctInfoMain;
//import com.sunyard.woopay.data.uidto.AcctInfoMainBookDto;
//import com.sunyard.woopay.service.account.service.AcctInfoMainService;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import lombok.AllArgsConstructor;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//
//
///**
// * 账户信息表
// *
// * @author daoq.c
// * @date 2021-11-23 21:25:41
// */
//@RestController
//@AllArgsConstructor
//@RequestMapping("/acctinfomain" )
//@Api(value = "acctinfomain", tags = "账户信息表管理")
//public class AcctInfoMainController {
//
//    private final  AcctInfoMainService acctInfoMainService;
//
//    /**
//     * 分页查询
//     * @param page 分页对象
//     * @param acctInfoMain 账户信息表
//     * @return
//     */
//    @ApiOperation(value = "分页查询", notes = "分页查询")
//    @GetMapping("/page" )
//    @PreAuthorize("@pms.hasPermission('account_acctinfomain_view')" )
//    public R getAcctInfoMainPage(Page page, AcctInfoMainBookDto acctInfoMain) {
//        return R.ok(acctInfoMainService.pageInfo(page, acctInfoMain));
//    }
//
//    /**
//     * 通过id查询账户信息表
//     * @param acctNo id
//     * @return R
//     */
//    @ApiOperation(value = "通过id查询", notes = "通过id查询")
//    @GetMapping("/{acctNo}" )
//    @PreAuthorize("@pms.hasPermission('account_acctinfomain_view')" )
//    public R getById(@PathVariable("acctNo" ) String acctNo) {
//        return R.ok(acctInfoMainService.getById(acctNo));
//    }
//
//    /**
//     * 新增账户信息表
//     * @param acctInfoMain 账户信息表
//     * @return R
//     */
//    @ApiOperation(value = "新增账户信息表", notes = "新增账户信息表")
//    @SysLog("新增账户信息表" )
//    @PostMapping
//    @PreAuthorize("@pms.hasPermission('account_acctinfomain_add')" )
//    public R save(@RequestBody AcctInfoMain acctInfoMain) {
//        return R.ok(acctInfoMainService.save(acctInfoMain));
//    }
//
//    /**
//     * 修改账户信息表
//     * @param acctInfoMain 账户信息表
//     * @return R
//     */
//    @ApiOperation(value = "修改账户信息表", notes = "修改账户信息表")
//    @SysLog("修改账户信息表" )
//    @PutMapping
//    @PreAuthorize("@pms.hasPermission('account_acctinfomain_edit')" )
//    public R updateById(@RequestBody AcctInfoMain acctInfoMain) {
//        return R.ok(acctInfoMainService.updateById(acctInfoMain));
//    }
//
//    /**
//     * 通过id删除账户信息表
//     * @param acctNo id
//     * @return R
//     */
//    @ApiOperation(value = "通过id删除账户信息表", notes = "通过id删除账户信息表")
//    @SysLog("通过id删除账户信息表" )
//    @DeleteMapping("/{acctNo}" )
//    @PreAuthorize("@pms.hasPermission('account_acctinfomain_del')" )
//    public R removeById(@PathVariable String acctNo) {
//        return R.ok(acctInfoMainService.removeById(acctNo));
//    }
//
//
//	/**
//	 * 分页查询
//	 * @param page 分页对象
//	 * @param acctInfoMain 账户信息表-资方/商户
//	 * @return
//	 */
//	@ApiOperation(value = "分页查询-资方/商户", notes = "分页查询-资方/商户")
//	@GetMapping("/pageMorF" )
//	@PreAuthorize("@pms.hasPermission('account_acctinfomain_view_mf')" )
//	public R pageInfoMorF(Page page, AcctInfoMainBookDto acctInfoMain) throws Exception {
//		return R.ok(acctInfoMainService.pageInfoMorF(page, acctInfoMain));
//	}
//
//	/**
//	 * 通过外部用户号查询账户信息表
//	 * @param outUserId
//	 * @return
//	 */
//	@ApiOperation(value = "通过外部用户号查询账户信息表", notes = "通过外部用户号查询账户信息表")
//	@GetMapping("/queryAcctBanlance/{outUserId}" )
//	@PreAuthorize("@pms.hasPermission('queryBanlance_view')" )
//	public R queryAcctBanlance(@PathVariable("outUserId" ) String outUserId) {
//		return R.ok(acctInfoMainService.queryAcctBanlance(outUserId));
//	}
//
//    /**
//     * 获取平台账户账簿信息(平台)
//     * @return
//     */
////    @Inner(value = false)
//    @ApiOperation(value = "获取平台账户账簿信息(平台)", notes = "获取平台账户账簿信息(平台)")
//    @GetMapping("/plat/getDetail" )
//    public Rresult queryPlatAcct() {
//        return acctInfoMainService.getDetailPlat();
//    }
//
//    /**
//     * 获取平台账户账簿信息(平台)
//     * @return
//     */
////    @Inner(value = false)
//    @ApiOperation(value = "不可提现余额(商户)", notes = "不可提现余额(商户)")
//    @PutMapping("/nonWithdraw" )
//    @PreAuthorize("@pms.hasPermission('nonWithdraw')" )
//    public Rresult nonWithdraw(@RequestBody AcctInfoMain acctInfoMain) {
//        return acctInfoMainService.nonWithdraw(acctInfoMain);
//    }
//}
