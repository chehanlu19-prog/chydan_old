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
//import com.sunyard.woopay.service.account.dto.req.AmtSplitAcctReqDto;
//import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctBatchReqDto;
//import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
//import com.sunyard.woopay.service.account.dto.req.SettleBalanceReqDto;
//import com.sunyard.woopay.service.account.dto.resp.AmtSplitAcctRespDto;
//import com.sunyard.woopay.service.account.dto.resp.AmtTradeAcctBatchRespDto;
//import com.sunyard.woopay.service.account.dto.resp.AmtTradeAcctRespDto;
//import com.sunyard.woopay.service.account.dto.resp.SettleBalanceRespDto;
//import com.sunyard.woopay.service.account.manager.TradeRecodManager;
//import com.sunyard.woopay.service.account.manager.TradeSettleManager;
//import com.sunyard.woopay.service.account.manager.TradeSplitManager;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import lombok.AllArgsConstructor;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//
///**
// * 账务交易
// *
// * @author daoq.c
// * @date 2021-11-23 21:25:41
// */
//@RestController
//@AllArgsConstructor
//@RequestMapping("/acct" )
//@Api(value = "acct", tags = "账务交易")
//public class AcctTradeController {
//
//    @Autowired
//    private TradeSplitManager tradeSplitManager;
//
//    @Autowired
//    private TradeRecodManager tradeRecodManager;
//
//    @Autowired
//    private TradeSettleManager tradeSettleManager;
//
//    /**
//     * 记账
//     * @param amtTradeAcctReqDto
//     * @return
//     */
//    @Inner(value = false)
//    @ApiOperation(value = "记账交易", notes = "记账交易")
//    @PostMapping("/trade/record" )
//    public R<AmtTradeAcctRespDto> tradeRecord(@RequestBody AmtTradeAcctReqDto amtTradeAcctReqDto) {
//        return tradeRecodManager.singleRecordAcctHandler(amtTradeAcctReqDto);
//    }
//
//    /**
//     * 批量记账
//     * @param amtTradeAcctBatchReqDto
//     * @return
//     */
//    @Inner(value = false)
//    @ApiOperation(value = "批量记账交易", notes = "批量记账交易")
//    @PostMapping("/trade/record/batch" )
//    public R<AmtTradeAcctBatchRespDto> tradeRecordBatch(@RequestBody AmtTradeAcctBatchReqDto amtTradeAcctBatchReqDto) {
//        return tradeRecodManager.batchRecordAcctHandler(amtTradeAcctBatchReqDto);
//    }
//
//    /**
//     * 分账
//     * @param amtSplitAcctReqDto
//     * @return
//     */
//    @Inner(value = false)
//    @ApiOperation(value = "分账交易", notes = "分账交易")
//    @PostMapping("/trade/split" )
//    public R<AmtSplitAcctRespDto> tradeSplit(@RequestBody AmtSplitAcctReqDto amtSplitAcctReqDto) {
//        return tradeSplitManager.splitAcctHandler(amtSplitAcctReqDto);
//    }
//
//    /**
//     * 资金结算
//     * @param settleBalanceReqDto
//     * @return
//     */
//    @Inner(value = false)
//    @ApiOperation(value = "资金结算", notes = "资金结算")
//    @PostMapping("/trade/settle")
//    public R<SettleBalanceRespDto> tradeSettle(@RequestBody SettleBalanceReqDto settleBalanceReqDto){
//        return tradeSettleManager.executeSettle(settleBalanceReqDto);
//    }
//
//}
