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

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.req.AmtSplitAcctReqDto;
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
import com.sunyard.woopay.service.account.dto.req.AmtWithdrawalAcctReqDto;
import com.sunyard.woopay.service.account.manager.AccountSplitManager;
import com.sunyard.woopay.service.account.manager.AccountTradeManager;
import com.sunyard.woopay.service.account.manager.AccountWithdrawalManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 账务交易
 *
 * @author daoq.c
 * @date 2021-11-23 21:23:16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/acct")
@Api(value = "acct", tags = "账务记账交易")
public class AccountTradeController {

    @Autowired
    private AccountTradeManager accountTradeManager;

    @Autowired
    private AccountSplitManager accountSplitManager;

    @Autowired
    private AccountWithdrawalManager accountWithdrawalManager;

    /**
     * 记账
     * @param amtTradeAcctReqDto
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "记账交易申请", notes = "记账交易申请")
    @PostMapping("/trade/record" )
    public R tradeAcctRecord(@RequestBody AmtTradeAcctReqDto amtTradeAcctReqDto) {
        return accountTradeManager.recordAcctTradeAmt(amtTradeAcctReqDto);
    }

    /**
     * 分账
     * @param amtSplitAcctReqDto
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "分账交易申请", notes = "分账交易申请")
    @PostMapping("/trade/split" )
    public R tradeAcctSplit(@RequestBody AmtSplitAcctReqDto amtSplitAcctReqDto) {
        return accountSplitManager.splitAcctTradeAmt(amtSplitAcctReqDto);
    }

    /**
     * 提现
     * @param amtWithdrawalAcctReqDto
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "提现交易申请", notes = "提现交易申请")
    @PostMapping("/trade/withdrawal" )
    public R tradeAcctWithdrawal(@RequestBody AmtWithdrawalAcctReqDto amtWithdrawalAcctReqDto) {
        return accountWithdrawalManager.withdrawalAcctTradeAmt(amtWithdrawalAcctReqDto);
    }

}
