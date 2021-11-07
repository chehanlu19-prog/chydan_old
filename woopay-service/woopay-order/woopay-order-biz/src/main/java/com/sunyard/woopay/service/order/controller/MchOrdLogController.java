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
import com.sunyard.woopay.service.order.service.MchOrdLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 商户订单流水表
 *
 * @author hwx
 * @date 2021-01-28 10:29:06
 */
@RestController
@AllArgsConstructor
@RequestMapping("/mchordlog" )
@Api(value = "mchordlog", tags = "商户订单流水表管理")
public class MchOrdLogController {

    private final  MchOrdLogService mchOrdLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param mchOrdLog 商户订单流水表
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('order_mchordlog_view')" )
    public R getMchOrdLogPage(Page page, MchOrdLog mchOrdLog) {
        return R.ok(mchOrdLogService.page(page, Wrappers.query(mchOrdLog)));
    }


    /**
     * 通过id查询商户订单流水表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('order_mchordlog_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(mchOrdLogService.getById(id));
    }

    /**
     * 新增商户订单流水表
     * @param mchOrdLog 商户订单流水表
     * @return R
     */
    @ApiOperation(value = "新增商户订单流水表", notes = "新增商户订单流水表")
    @SysLog("新增商户订单流水表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('order_mchordlog_add')" )
    public R save(@RequestBody MchOrdLog mchOrdLog) {
        return R.ok(mchOrdLogService.save(mchOrdLog));
    }

    /**
     * 修改商户订单流水表
     * @param mchOrdLog 商户订单流水表
     * @return R
     */
    @ApiOperation(value = "修改商户订单流水表", notes = "修改商户订单流水表")
    @SysLog("修改商户订单流水表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('order_mchordlog_edit')" )
    public R updateById(@RequestBody MchOrdLog mchOrdLog) {
        return R.ok(mchOrdLogService.updateById(mchOrdLog));
    }

    /**
     * 通过id删除商户订单流水表
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除商户订单流水表", notes = "通过id删除商户订单流水表")
    @SysLog("通过id删除商户订单流水表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('order_mchordlog_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(mchOrdLogService.removeById(id));
    }

    /**
     * 通过主单流水号查询商户订单流水表
     * @param mchOrdLog mchOrdLog
     * @return R
     */
    @ApiOperation(value = "通过主单流水号查询商户订单流水表", notes = "通过主单流水号查询商户订单流水表")
    @GetMapping("/mchordinfo" )
    public R getListByOrdId(MchOrdLog mchOrdLog) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq(mchOrdLog.getMasterReqOrdId()!=null,"master_req_ord_id",mchOrdLog.getMasterReqOrdId())
                .eq(mchOrdLog.getBizSysId()!=null,"biz_sys_id",mchOrdLog.getBizSysId());
        List<MchOrdLog> list=mchOrdLogService.list(queryWrapper);
        return R.ok(list);
    }

	/**
	 * 根据主订单号查询商户订单
	 * @param masterOrdId
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/findMchOrdByOrdLogId.do")
	ResponseDto<List<MchOrdLog>> findMchOrdById(@RequestParam(value = "bizSysId")String bizSysId,@RequestParam(value = "masterOrdId")String masterOrdId){
		return ResponseDto.successResp(mchOrdLogService.findMchOrdByMasterOrdId(bizSysId,masterOrdId));
	}


	/**
	 * 更新商户列表信息
	 * @param mchOrdLogList
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/updateMchOrdLogs.do")
	ResponseDto updateMchOrdLogs(@RequestBody List<MchOrdLog> mchOrdLogList){
		boolean result =mchOrdLogService.updateBatchById(mchOrdLogList);
		return ResponseDto.successResp(result);
	}


	/**
	 * 查询商户订单信息
	 * @param bizSysId
	 * @param mchOrdId
	 * @param sellerId
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/selectMchOrdLog.do")
	ResponseDto<MchOrdLog> selectMchOrdLog(@RequestParam(value = "bizSysId")String bizSysId,
										   @RequestParam(value = "mchOrdId")String mchOrdId,
										   @RequestParam(value = "sellerId")String sellerId){
		return ResponseDto.successResp(mchOrdLogService.selectMchOrdLog(bizSysId,mchOrdId,sellerId));

	}

	/**
	 * 更新商户订单信息
	 * @param mchOrdLog
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/updateMchOrdLog.do")
	ResponseDto updatemchOrdLog(@RequestBody MchOrdLog mchOrdLog){
		return ResponseDto.successResp(mchOrdLogService.update(mchOrdLog));
	}


	/**
	 * 更新商户订单信息
	 * @param mchOrdLog
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/updateMchOrderSendMessageFlag.do")
	ResponseDto updateMchOrderSendMessageFlag(@RequestBody MchOrdLog mchOrdLog){
		return ResponseDto.successResp(mchOrdLogService.updateMchOrderSendMessageFlag(mchOrdLog));
	}

	/**
	 * 根据主订单信息查询商户单中的网关渠道编号
	 * @param bizSysId
	 * @param mchPayOrdId
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/selectMchOrdLogGateChnIdByMasterOrdId.do")
	ResponseDto<String> selectMchOrdLogGateChnIdByMasterOrdId(@RequestParam(value = "bizSysId") String bizSysId, @RequestParam(value = "mchPayOrdId") String mchPayOrdId){
		return ResponseDto.successResp(mchOrdLogService.selectMchOrdLogGateChnIdByMasterOrdId(bizSysId,mchPayOrdId));
	}


	/**
	 * 查询当日业务系统下产生交易的所有收款商户
	 * @param bizSysId
	 * @param txnDate
	 * @return
	 */
	@Inner(value = false)
	@PostMapping("/queryMerchant.do")
	public R queryMerchant(@RequestParam(value="bizSysId") String bizSysId, @RequestParam(value="txnDate") String txnDate){
		return R.ok(mchOrdLogService.queryMerchants(bizSysId, txnDate));
	}

	/**
	 * 统计商户订单数据量
	 * @param bizSysId
	 * @param merchantId
	 * @param txnDate
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/countPayOrder.do")
	public R countPayOrder(@RequestParam(value="bizSysId") String bizSysId,
						   @RequestParam(value="merchantId") String merchantId, @RequestParam(value="txnDate") String txnDate){
		return R.ok(mchOrdLogService.countPayOrder(bizSysId, merchantId, txnDate));
	}

	/**
	 * 分页查询商户订单数据
	 * @param pageSize
	 * @param startIndex
	 * @param bizSysId
	 * @param txnDate
	 * @param merchantId
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/pageQueryPayOrder.do")
	public R pageQueryPayOrder(@RequestParam("pageSize") int pageSize, @RequestParam("startIndex") int startIndex,
							   @RequestParam(value="bizSysId") String bizSysId, @RequestParam(value="merchantId") String merchantId,
							   @RequestParam(value="txnDate") String txnDate){
		return R.ok(mchOrdLogService.pageQueryPayOrder(pageSize, startIndex, bizSysId, merchantId, txnDate));
	}
}
