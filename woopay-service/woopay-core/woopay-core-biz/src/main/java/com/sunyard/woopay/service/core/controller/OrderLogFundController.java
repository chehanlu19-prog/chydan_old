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

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.kuye.chydan.service.order.dto.OrderLogFundDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.data.po.PlatFundOperateLogReqDto;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 资金操作订单流水表
 *
 * @author pigx code order
 * @date 2021-12-16 17:33:04
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/orderlogfund")
@Api(value = "orderlogfund", tags = "资金操作订单流水表管理")
public class OrderLogFundController {

    private final OrderLogFundService orderLogFundService;

    /**
     * 分页查询
     *
     * @param page         分页对象
     * @param orderLogFund 资金操作订单流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page")
    @PreAuthorize("@pms.hasPermission('data_orderlogfund_view')")
    public R getOrderLogFundPage(Page page, OrderLogFundDto orderLogFund) {
        return R.ok(orderLogFundService.pageInfo(page, orderLogFund));
    }

    /**
     * 分页查询
     *
     * @param page         分页对象
     * @param orderLogFund 资金操作订单流水表
     * @return
     */
    @ApiOperation(value = "商户分页查询", notes = "商户分页查询")
    @GetMapping("/mchnt/page")
    @PreAuthorize("@pms.hasPermission('mchnt_data_orderlogfund_view')")
    public R getOrderLogFundPageWithMchnt(Page page, OrderLogFundDto orderLogFund) {
        WoopayUser user = SecurityUtils.getUser();
        if (!StringUtils.equals(user.getOrganType(), "M")) {
            return R.failed("非法用户");
        }
        if(StringUtils.isEmpty(user.getOrganId())){
            return R.failed("非法用户");
        }
        orderLogFund.setBlngSrcTp(user.getOrganType());
        orderLogFund.setBlngSrcId(user.getOrganId());
        return R.ok(orderLogFundService.pageInfo(page, orderLogFund));
    }


    /**
     * 通过id查询资金操作订单流水表
     *
     * @param orderId id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{orderId}")
    @PreAuthorize("@pms.hasPermission('data_orderlogfund_view')")
    public R getById(@PathVariable("orderId") String orderId) {
        return R.ok(orderLogFundService.getById(orderId));
    }



	@Inner(value = false)
	@ApiOperation(value = "查询充值/提现订单", notes = "查询充值/提现订单")
	@RequestMapping(value = "/withdrawandrecharge/query")
	public R<OrderLogFund> queryWithdrawAndRecharge(@RequestParam("outOrderId") String outOrderId) {
		return R.ok(orderLogFundService.queryWithdrawandRecharge(outOrderId,null));
	}

    /**
     * 资金操作记录（平台）
     * @param
     * @return
     */
    //@Inner(value = false)
    @ApiOperation(value = "资金操作记录（平台）", notes = "资金操作记录（平台")
    @PostMapping(value = "/plat/page")
    public NewApiRespDto platFundOperateLog(@RequestBody PlatFundOperateLogReqDto reqDto) {
        //获取当前登录用户信息
        WoopayUser woopayUser = SecurityUtils.getUser();
        if (woopayUser == null || woopayUser.getOrganId() == null || woopayUser.getOrganType() == null) {
            //登录用户信息未获取到，返回访问权限不足
            return NewApiRespDto.fail("FAIL","访问权限不足");
        }
        String organId = woopayUser.getOrganId();
        String organType = woopayUser.getOrganType();
        //商户查询时,只查询商户编号为当前机构编号的数据
        if (!organType.equals("P")) {
            //登录的用户不属于平台类型
            return NewApiRespDto.fail("FAIL","访问权限不足");
        }
        reqDto.setBlngSrcTp(organType);
        reqDto.setBlngSrcId(organId);
        return NewApiRespDto.success(NewResponseDto.successResp(orderLogFundService.platFundOperateLog(reqDto)));
    }

    /**
     * 资金操作记录（资方）
     * @param
     * @return
     */
    @ApiOperation(value = "资金操作记录（资方）", notes = "资金操作记录（资方）")
    @PostMapping(value = "/funder/page")
    public NewApiRespDto fundFundOperateLog(@RequestBody PlatFundOperateLogReqDto reqDto) {
        //获取当前登录用户信息
        WoopayUser woopayUser = SecurityUtils.getUser();
        if (woopayUser == null || woopayUser.getOrganId() == null || woopayUser.getOrganType() == null) {
            //登录用户信息未获取到，返回访问权限不足
            return NewApiRespDto.fail("FAIL","访问权限不足");
        }
        String organId = woopayUser.getOrganId();
        String organType = woopayUser.getOrganType();
        //商户查询时,只查询商户编号为当前机构编号的数据
        if (!organType.equals("F")) {
            //登录的用户不属于资方类型
            return NewApiRespDto.fail("FAIL","访问权限不足");
        }
        reqDto.setBlngSrcTp(organType);
        reqDto.setBlngSrcId(organId);
        return NewApiRespDto.success(NewResponseDto.successResp(orderLogFundService.platFundOperateLog(reqDto)));
    }

    /**
     * 资金操作记录（资方）
     * @param
     * @return
     */
    @ApiOperation(value = "资金操作记录（商户）", notes = "资金操作记录（商户）")
    @PostMapping(value = "/merchant/page")
    public NewApiRespDto merchantFundOperateLog(@RequestBody PlatFundOperateLogReqDto reqDto) {
        //获取当前登录用户信息
        WoopayUser woopayUser = SecurityUtils.getUser();
        if (woopayUser == null || woopayUser.getOrganId() == null || woopayUser.getOrganType() == null) {
            //登录用户信息未获取到，返回访问权限不足
            return NewApiRespDto.fail("FAIL","访问权限不足");
        }
        String organId = woopayUser.getOrganId();
        String organType = woopayUser.getOrganType();
        //商户查询时,只查询商户编号为当前机构编号的数据
        if (!organType.equals("M")) {
            //登录的用户不属于资方类型
            return NewApiRespDto.fail("FAIL","访问权限不足");
        }
        reqDto.setBlngSrcTp(organType);
        reqDto.setBlngSrcId(organId);
        return NewApiRespDto.success(NewResponseDto.successResp(orderLogFundService.platFundOperateLog(reqDto)));
    }

    /**
     * 资金操作记录导出
     */
//	@Inner(value = false)
    @ApiOperation(value = "资金操作记录导出", notes = "资金操作记录导出")
    @PostMapping(value = "/export")
    @PreAuthorize("@pms.hasPermission('fund_log_export')" )
    public void mchOrderExport(@RequestBody PlatFundOperateLogReqDto req, HttpServletResponse httpServletResponse) {
        orderLogFundService.fundLogExport(req,httpServletResponse);
    }
}
