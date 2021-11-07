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

package com.sunyard.woopay.service.order.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayChnLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.service.MchOrdLogService;
import com.sunyard.woopay.service.order.service.MchOrdOnlinePayChnLogService;
import com.sunyard.woopay.service.order.service.MchOrdOnlinePayLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;


/**
 * 商户线上支付流水表
 *
 * @author hwx
 * @date 2021-01-28 10:27:53
 */
@RestController
@AllArgsConstructor
@RequestMapping("/mchordonlinwoopaylog" )
@Api(value = "mchordonlinwoopaylog", tags = "商户线上支付流水表管理")
public class MchOrdOnlinePayLogController {

    private final  MchOrdOnlinePayLogService mchOrdOnlinePayLogService;

    private final MchOrdOnlinePayChnLogService mchOrdOnlinePayChnLogService;

    private final MchOrdLogService mchOrdLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param mchOrdOnlinePayLog 商户线上支付流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
//    @PreAuthorize("@pms.hasPermission('order_mchordonlinwoopaylog_view')" )
    public R getMchOrdOnlinePayLogPage(Page page, MchOrdOnlinePayLog mchOrdOnlinePayLog) {
        return R.ok(mchOrdOnlinePayLogService.page(page, Wrappers.query(mchOrdOnlinePayLog)));
    }


    /**
     * 通过id查询商户线上支付流水表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('order_mchordonlinwoopaylog_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(mchOrdOnlinePayLogService.getById(id));
    }

    /**
     * 新增商户线上支付流水表
     * @param mchOrdOnlinePayLog 商户线上支付流水表
     * @return R
     */
    @ApiOperation(value = "新增商户线上支付流水表", notes = "新增商户线上支付流水表")
    @SysLog("新增商户线上支付流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('order_mchordonlinwoopaylog_add')" )
    public R save(@RequestBody MchOrdOnlinePayLog mchOrdOnlinePayLog) {
        return R.ok(mchOrdOnlinePayLogService.save(mchOrdOnlinePayLog));
    }

    /**
     * 修改商户线上支付流水表
     * @param mchOrdOnlinePayLog 商户线上支付流水表
     * @return R
     */
    @ApiOperation(value = "修改商户线上支付流水表", notes = "修改商户线上支付流水表")
    @SysLog("修改商户线上支付流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('order_mchordonlinwoopaylog_edit')" )
    public R updateById(@RequestBody MchOrdOnlinePayLog mchOrdOnlinePayLog) {
        return R.ok(mchOrdOnlinePayLogService.updateById(mchOrdOnlinePayLog));
    }

    /**
     * 通过id删除商户线上支付流水表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除商户线上支付流水表", notes = "通过id删除商户线上支付流水表")
    @SysLog("通过id删除商户线上支付流水表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('order_mchordonlinwoopaylog_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(mchOrdOnlinePayLogService.removeById(id));
    }

    /**
     * 通过主单流水号查询商户订单流水表
     * @param mchOrdLog mchOrdLog
     * @return R
     */
    @GetMapping("/mchordlineinfo" )
    public R getListByOrdId(MchOrdLog mchOrdLog) {
        List<MchOrdLog> list=mchOrdLogService.selectByTabList(mchOrdLog);
        return R.ok(list);
    }

    /**
     * 通过主单流水号查询商户子单详情表 (前端需要调整，目前)
     * @param mchOrdOnlinePayChnLog mchOrdOnlinePayChnLog
     * @return R
     */
    @GetMapping("/mchpaychnlog" )
    public R getPayChnLog(MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq(mchOrdOnlinePayChnLog.getBizSysId()!=null,"biz_sys_id",mchOrdOnlinePayChnLog.getBizSysId())
                .eq(mchOrdOnlinePayChnLog.getMchOrdId()!=null,"mch_ord_id",mchOrdOnlinePayChnLog.getMchOrdId())
                .eq(mchOrdOnlinePayChnLog.getMerchantId()!=null,"merchant_id",mchOrdOnlinePayChnLog.getMerchantId())
				.eq(mchOrdOnlinePayChnLog.getGateChnId()!=null,"gate_chn_id",mchOrdOnlinePayChnLog.getGateChnId())
				.eq(mchOrdOnlinePayChnLog.getChnReqPayOrdId()!=null,"chn_req_pay_ord_id",mchOrdOnlinePayChnLog.getChnReqPayOrdId());
        return R.ok(mchOrdOnlinePayChnLogService.getOne(queryWrapper));
    }



	/**
	 * 更新商户线上支付流水
	 * @param chOrdOnlinePayLogList
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("updateMchOrdOnlinePayLogs.do")
	ResponseDto updateMchOrdOnlinePayLogs(@RequestBody List<MchOrdOnlinePayLog> chOrdOnlinePayLogList){
		return ResponseDto.successResp(mchOrdOnlinePayLogService.updateBatchById(chOrdOnlinePayLogList));
	}

	/**
	 * 根据商户订单查询商户线上支付流水
	 * @param bizSysId
	 * @param mchOrdId
	 * @param merchantId
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/findMchOnlineById.do")
	ResponseDto<MchOrdOnlinePayLog> findMchOnlineById(@RequestParam(value = "bizSysId")String bizSysId,@RequestParam(value = "mchOrdId")String mchOrdId,@RequestParam(value = "merchantId")String merchantId){
		return ResponseDto.successResp(mchOrdOnlinePayLogService.findMchOnlineByMchOrdId(bizSysId,mchOrdId,merchantId));
	}


	/**
	 * 查询商户线上支付流水信息
	 * @param bizSysId
	 * @param mchPayOrdId
	 * @param sellerId
	 * @return
	 */
	@Inner(value = false)
	@PostMapping("/selectMchOrdOnlinePayLog.do")
	ResponseDto<MchOrdOnlinePayLog> selectMchOrdOnlinePayLog(@Valid @RequestParam(value = "bizSysId")String bizSysId,
															 @RequestParam(value = "mchPayOrdId")String mchPayOrdId,
															 @RequestParam(value = "sellerId") String sellerId){
		return ResponseDto.successResp(mchOrdOnlinePayLogService.selectMchOrdOnlinePayLog(bizSysId,mchPayOrdId,sellerId));
	}


	/**
	 * 根据商户请求订单号或商户支付订单号查询商户线上支付订单
	 * @param bizSysId
	 * @param sellerId
	 * @param mchOrdId
	 * @param mchPayOrdId
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/selectMchOrdOnlinePayLogByReqOrPay.do")
	ResponseDto<MchOrdOnlinePayLog> selectMchOrdOnlinePayLogByReqOrPay(@RequestParam(name = "bizSysId")String bizSysId,
																	   @RequestParam(name = "sellerId") String sellerId,
																	   @RequestParam(name = "mchOrdId",required = false) String mchOrdId,
																	   @RequestParam(name = "mchPayOrdId",required = false)String mchPayOrdId){
		return ResponseDto.successResp(mchOrdOnlinePayLogService.selectMchOrdOnlinePayLogByReqOrPay(bizSysId,sellerId,mchOrdId,mchPayOrdId));
	}

	/**
	 * 更新商户线上支付订单信息
	 * @param mchOrdOnlinePayLog
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/updateMchOrdOnlinePayLog.do")
	ResponseDto updateMchOrdOnlinePayLog(@Valid @RequestBody MchOrdOnlinePayLog mchOrdOnlinePayLog){
		return ResponseDto.successResp(mchOrdOnlinePayLogService.updateById(mchOrdOnlinePayLog));
	}




}
