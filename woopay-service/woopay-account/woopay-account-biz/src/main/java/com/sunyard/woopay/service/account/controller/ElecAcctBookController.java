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
//import com.sunyard.woopay.common.core.util.R;
//import com.sunyard.woopay.common.security.annotation.Inner;
//import com.sunyard.woopay.data.po.ElecBookPo;
//import com.sunyard.woopay.service.account.dto.req.*;
//import com.sunyard.woopay.service.account.dto.resp.BookQueryRespDto;
//import com.sunyard.woopay.service.account.manager.MktpoolManager;
//import com.sunyard.woopay.service.account.manager.OpenElecBookManager;
//import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import lombok.AllArgsConstructor;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//
//
///**
// * 电子账户账簿管理
// *
// * @author daoq.c
// * @date 2021-11-23 21:25:41
// */
//@RestController
//@AllArgsConstructor
//@RequestMapping("/elec")
//@Api(value = "elec", tags = "电子账户账簿管理")
//public class ElecAcctBookController {
//
//    @Autowired
//    private OpenElecBookManager openElecBookManager;
//
//
//    @Autowired
//    private MktpoolManager mktpoolManager;
//
//    @Autowired
//    private AcctInfoElecBookService acctInfoElecBookService;
//
//    /**
//     * 电子账簿批量查询
//     *
//     * @param bookBatchQueryReqDto
//     * @return
//     */
//    @Inner(value = false)
//    @ApiOperation(value = "电子账簿批量查询", notes = "电子账簿批量查询")
//    @PostMapping("/book/query/batch")
//    public R batchQueryElecBook(@RequestBody BookBatchQueryReqDto bookBatchQueryReqDto) {
//        return openElecBookManager.batchQueryElecBook(bookBatchQueryReqDto);
//    }
//
//    /**
//     * 电子账簿查询
//     *
//     * @param elecBookBatchQueryReqDto
//     * @return
//     */
//    @Inner(value = false)
//    @ApiOperation(value = "电子账簿查询", notes = "电子账簿查询")
//    @PostMapping("/book/query")
//    public R queryElecBook(@RequestBody ElecBookBatchQueryReqDto elecBookBatchQueryReqDto) {
//        return openElecBookManager.queryElecBook(elecBookBatchQueryReqDto);
//    }
//
//    /**
//     * 电子账簿查询，根据账簿号
//     *
//     * @param bookNo
//     * @return
//     */
//    @Inner(value = false)
//    @ApiOperation(value = "电子账簿查询，根据账簿号", notes = "电子账簿查询，根据账簿号")
//    @RequestMapping("/book/query/bookNo")
//    public R queryByBookNo(@RequestParam("bookNo") String bookNo) {
//        return openElecBookManager.queryByBookNo(bookNo);
//    }
//
//    /**
//     * 电子账簿创建
//     *
//     * @param elecBookCreateReqDto
//     * @return
//     */
//    @Inner(value = false)
//    @ApiOperation(value = "电子账簿创建", notes = "电子账簿创建")
//    @RequestMapping("/book/create")
//    public R queryByBookNo(@RequestBody ElecBookCreateReqDto elecBookCreateReqDto) {
//        return openElecBookManager.createElecBook(elecBookCreateReqDto);
//    }
//
//    /**
//     * 查询电子账户
//     *
//     * @param elecAcctQueryReqDto
//     * @return
//     */
//    @Inner(value = false)
//    @ApiOperation(value = "查询电子账户", notes = "查询电子账户")
//    @PostMapping("/acct/query")
//    public R queryElecBook(@RequestBody ElecAcctQueryReqDto elecAcctQueryReqDto) {
//        return openElecBookManager.queryElecAcct(elecAcctQueryReqDto);
//    }
//
//    /**
//     * 电子账簿查询
//     *
//     * @param
//     * @return
//     */
//    @Inner(value = false)
//    @ApiOperation(value = "电子账簿查询", notes = "电子账簿查询")
//    @RequestMapping("/book/findOne")
//    public R<ElecBookPo> queryElecBook(@RequestParam("acctNo") String acctNo, @RequestParam("bookType") String bookType) {
//        return R.ok(openElecBookManager.queryElecBook(acctNo, bookType));
//    }
//
//    /**
//     * 电子账簿查询
//     * @param bookQueryReqDto
//     * @return
//     */
//    @Inner(value = false)
//    @ApiOperation(value = "电子账簿查询", notes = "电子账簿查询")
//    @PostMapping("/book/findElecBook")
//    public R<BookQueryRespDto> findElecBook(@RequestBody BookQueryReqDto bookQueryReqDto) {
//        return openElecBookManager.findElecBook(bookQueryReqDto);
//    }
//
//    /**
//     * 营销池资金申请/追加
//     * @param mktPoolReqDto
//     * @return
//     */
//    @Inner(value = false)
//    @ApiOperation(value = "营销池资金申请/追加", notes = "营销池资金申请/追加")
//    @PostMapping("/book/applyAndAppendElecBook")
//    public R applyAndAppendElecBook(@RequestBody MktPoolReqDto mktPoolReqDto) {
//        return mktpoolManager.applyAndAppendMkt(mktPoolReqDto);
//    }
//
//    /**
//     * 营销池资金释放
//     * @param mktPoolReqDto
//     * @return
//     */
//    @Inner(value = false)
//    @ApiOperation(value = "营销池资金释放", notes = "营销池资金释放")
//    @PostMapping("/book/releaseElecBook")
//    public R releaseElecBook(@RequestBody MktPoolReqDto mktPoolReqDto) {
//        return mktpoolManager.releaseMkt(mktPoolReqDto);
//    }
//
//    /**
//     * 电子账簿内资金划转
//     * @param transElecDto
//     * @return
//     */
//    @Inner(value = false)
//    @ApiOperation(value = "电子账簿内资金划转", notes = "电子账簿内资金划转")
//    @PostMapping("/book/transElecBook")
//    public R transElecBook(@RequestBody TransElecDto transElecDto) {
//        return acctInfoElecBookService.transElecBook(transElecDto);
//    }
//
//}
