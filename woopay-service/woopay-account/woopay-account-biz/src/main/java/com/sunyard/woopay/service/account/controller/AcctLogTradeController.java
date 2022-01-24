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
import com.sunyard.woopay.data.entity.AcctLogTrade;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.service.account.service.AcctLogTradeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 账户流水表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@RestController
@AllArgsConstructor
@RequestMapping("/acctlogtrade" )
@Api(value = "acctlogtrade", tags = "账户流水表管理")
public class AcctLogTradeController {

    private final  AcctLogTradeService acctLogTradeService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param acctLogTrade 账户流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('account_acctlogtrade_view')" )
    public R getAcctLogTradePage(Page page, AcctLogTrade acctLogTrade) {
        return R.ok(acctLogTradeService.page(page, Wrappers.query(acctLogTrade)));
    }


    /**
     * 通过id查询账户流水表
     * @param acctId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{acctId}" )
    @PreAuthorize("@pms.hasPermission('account_acctlogtrade_view')" )
    public R getById(@PathVariable("acctId" ) String acctId) {
        return R.ok(acctLogTradeService.getById(acctId));
    }

    /**
     * 新增账户流水表
     * @param acctLogTrade 账户流水表
     * @return R
     */
    @ApiOperation(value = "新增账户流水表", notes = "新增账户流水表")
    @SysLog("新增账户流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('account_acctlogtrade_add')" )
    public R save(@RequestBody AcctLogTrade acctLogTrade) {
        return R.ok(acctLogTradeService.save(acctLogTrade));
    }

    /**
     * 修改账户流水表
     * @param acctLogTrade 账户流水表
     * @return R
     */
    @ApiOperation(value = "修改账户流水表", notes = "修改账户流水表")
    @SysLog("修改账户流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('account_acctlogtrade_edit')" )
    public R updateById(@RequestBody AcctLogTrade acctLogTrade) {
        return R.ok(acctLogTradeService.updateById(acctLogTrade));
    }

    /**
     * 通过id删除账户流水表
     * @param acctId id
     * @return R
     */
    @ApiOperation(value = "通过id删除账户流水表", notes = "通过id删除账户流水表")
    @SysLog("通过id删除账户流水表" )
    @DeleteMapping("/{acctId}" )
    @PreAuthorize("@pms.hasPermission('account_acctlogtrade_del')" )
    public R removeById(@PathVariable String acctId) {
        return R.ok(acctLogTradeService.removeById(acctId));
    }

    /**
     * 统计账户记账日在途账簿，退款出金
     * @param blngSrcId
     * @param blngSrcTp
     * @param acctDate
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "统计账户在途账簿出金", notes = "统计账户在途账簿出金")
    @RequestMapping("/count/out/pendAmt")
    public R<CollectionPo> countOutPendAmt(@RequestParam("blngSrcId") String blngSrcId, @RequestParam("blngSrcTp") String blngSrcTp, @RequestParam("galleryId") String galleryId, @RequestParam("acctDate") String acctDate) {
        return R.ok(acctLogTradeService.countOutPendAmt(blngSrcId, blngSrcTp, galleryId, acctDate));
    }
}
