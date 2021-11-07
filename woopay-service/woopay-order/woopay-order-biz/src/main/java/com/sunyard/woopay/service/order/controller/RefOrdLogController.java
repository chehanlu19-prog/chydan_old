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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.exchange.dto.OrderRefundReqDto;
import com.sunyard.woopay.service.order.manager.OrderManager;
import com.sunyard.woopay.service.order.po.RefOrdLog;
import com.sunyard.woopay.service.order.service.RefOrdLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


/**
 * 订单退款主表流水
 *
 * @author pigx code generator
 * @date 2021-03-09 14:32:26
 */
@RestController
@AllArgsConstructor
@RequestMapping("/refordlog" )
@Api(value = "refordlog", tags = "订单退款主表流水管理")
public class RefOrdLogController {

    private final  RefOrdLogService refOrdLogService;

	@Autowired
	private OrderManager ordLogManager;

    /**
     * 分页查询
     * @param page 分页对象
     * @param refOrdLog 订单退款主表流水
     * @return
     */
    @ApiOperation(value = "分页查询", notes = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('service.order_refordlog_view')" )
    public R getRefOrdLogPage(Page page, RefOrdLog refOrdLog) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq(refOrdLog.getBizSysId()!=null,"biz_sys_id",refOrdLog.getBizSysId())
				.eq(refOrdLog.getReqRefOrdId()!=null,"req_ref_ord_id",refOrdLog.getReqRefOrdId())
				.eq(refOrdLog.getRefOrdId()!=null,"ref_ord_id",refOrdLog.getRefOrdId())
				.eq(refOrdLog.getTxnStatus()!=null,"txn_status",refOrdLog.getTxnStatus())
				.eq(refOrdLog.getOrgPayOrdId()!=null,"org_pay_ord_id",refOrdLog.getOrgPayOrdId())
				.eq(refOrdLog.getOrgReqOrdId()!=null,"org_req_ord_id",refOrdLog.getOrgReqOrdId())
				.eq(refOrdLog.getCrtDate()!=null,"crt_date",refOrdLog.getCrtDate()).orderByDesc("id");
        return R.ok(refOrdLogService.page(page, queryWrapper));
    }


    /**
     * 通过id查询订单退款主表流水
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('service.order_refordlog_view')" )
    public R getById(@PathVariable("id" ) String id) {
        return R.ok(refOrdLogService.getById(id));
    }

    /**
     * 新增订单退款主表流水
     * @param refOrdLog 订单退款主表流水
     * @return R
     */
    @ApiOperation(value = "新增订单退款主表流水", notes = "新增订单退款主表流水")
    @SysLog("新增订单退款主表流水" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('service.order_refordlog_add')" )
    public R save(@RequestBody RefOrdLog refOrdLog) {
        return R.ok(refOrdLogService.save(refOrdLog));
    }

    /**
     * 修改订单退款主表流水
     * @param refOrdLog 订单退款主表流水
     * @return R
     */
    @ApiOperation(value = "修改订单退款主表流水", notes = "修改订单退款主表流水")
    @SysLog("修改订单退款主表流水" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('service.order_refordlog_edit')" )
    public R updateById(@RequestBody RefOrdLog refOrdLog) {
        return R.ok(refOrdLogService.updateById(refOrdLog));
    }

    /**
     * 通过id删除订单退款主表流水
     * @param id id
     * @return R
     */
    @ApiOperation(value = "通过id删除订单退款主表流水", notes = "通过id删除订单退款主表流水")
    @SysLog("通过id删除订单退款主表流水" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('service.order_refordlog_del')" )
    public R removeById(@PathVariable String id) {
        return R.ok(refOrdLogService.removeById(id));
    }


	/**
	 * 查询退款订单流水
	 * @param bizSysId
	 * @param bizUsrId
	 * @param orgPayOrdId
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/selectRefOrdLogs.do")
	ResponseDto<List<RefOrdLog>> selectRefOrdLogs(@RequestParam(value = "bizSysId")String bizSysId,
												  @RequestParam(value = "bizUsrId")String bizUsrId,
												  @RequestParam(name = "mchOrdId",required = false)String mchOrdId,
												  @RequestParam(name = "orgPayOrdId",required = false)String orgPayOrdId,
												  @RequestParam(value = "status")String status){
		return ResponseDto.successResp(refOrdLogService.selectRefOrdLogs(bizSysId,bizUsrId,mchOrdId,orgPayOrdId,status));
	}

	/**
	 * 创建退款主订单流水
	 * @param refOrdLog
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/insertRefOrdLog.do")
	ResponseDto insertRefOrdLog(@RequestBody RefOrdLog refOrdLog){
		return ResponseDto.successResp(refOrdLogService.save(refOrdLog));
	}

	/**
	 * 根据请求退款订单号或退款业务订单号查询对应的退款订单信息
	 * @param bizSysId
	 * @param sellerId
	 * @param reqRefOrdId
	 * @param refOrdId
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/selectRefOrdLog.do")
	ResponseDto<RefOrdLog> selectRefOrdLog(@RequestParam(name = "bizSysId") String bizSysId,
										   @RequestParam(name = "sellerId") String sellerId,
										   @RequestParam(name = "reqRefOrdId", required = false) String reqRefOrdId,
										   @RequestParam(name = "refOrdId", required = false) String refOrdId){
		return ResponseDto.successResp(refOrdLogService.selectRefOrdLog(bizSysId,sellerId,reqRefOrdId,refOrdId));
	}

	/**
	 * 订单退款
	 * @param reqDto
	 * @return
	 */
	@ApiOperation(value = "订单退款", notes = "订单退款")
	@SysLog("订单退款" )
	@PostMapping(value = "/orderRefundOrd")
	@PreAuthorize("@pms.hasPermission('order_refordlog_refund')" )
	public R orderRefundOrd(@RequestBody ApiReqDto<OrderRefundReqDto> reqDto){
		return R.ok(refOrdLogService.orderRefundOrd(reqDto));
	}

	/**
	 * 根据请求退款订单号查询退款订单信息
	 * @param bizSysId
	 * @param reqRefOrdId
	 * @param bizUsrId
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/selectRefundLogByReqRef.do")
	ResponseDto<RefOrdLog> selectRefundLogByReqRef(@RequestParam(value = "bizSysId")String bizSysId,
										   @RequestParam(value = "reqRefOrdId")String reqRefOrdId,
										   @RequestParam(value = "bizUsrId") String bizUsrId){
		return ResponseDto.successResp(refOrdLogService.selectRefundLogByReqRef(bizSysId,reqRefOrdId,bizUsrId));
	}

	/**
	 * 根据退款业务流水号查询退款流水
	 * @param refOrdId
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/selectRefOrdLogByRefOrdId.do")
	ResponseDto<RefOrdLog> selectRefOrdLogByRefOrdId(@RequestParam(value = "refOrdId")String refOrdId){
		return ResponseDto.successResp(refOrdLogService.selectRefOrdLogByRefOrdId(refOrdId));
	}

	/**
	 * 更新退款流水中的记账状态
	 * @param refOrdLog
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/updateRefundOrdersAcctStatus.do")
	ResponseDto updateRefundOrdersAcctStatus(@RequestBody RefOrdLog refOrdLog ){
		return ordLogManager.updateRefundOrdersAcctStatus(refOrdLog);
	}

	/**
	 * 创建退款主订单流水和线上退款流水
	 * @param refMap
	 * @return
	 */
	@Inner(value = false)
	@PostMapping("/createRefOrders.do")
	ResponseDto createRefOrders(@RequestBody Map<String,Object> refMap){
		return ResponseDto.successResp(ordLogManager.createRefOrders(refMap));
	}

	/**
	 * 查询退款订单流水
	 * @param bizSysId
	 * @param merChantId
	 * @param reqRefOrdId
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/selectRefOrdLogByReqRefOrdId.do")
	ResponseDto<RefOrdLog> selectRefOrdLogByReqRefOrdId(@RequestParam("bizSysId") String bizSysId,
														@RequestParam("merChantId") String merChantId,
														@RequestParam("reqRefOrdId") String reqRefOrdId) {
		return ResponseDto.successResp(refOrdLogService.selectRefundLogByReqRef(bizSysId,reqRefOrdId,merChantId));
	}

	/**
	 * 更新退款订单信息
	 * @param refOrdLog
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/updateRefOrders.do")
	ResponseDto updateRefOrders(@RequestBody RefOrdLog refOrdLog){
		try {
			return ResponseDto.successResp(ordLogManager.updateRefOrders(refOrdLog));
		}catch (Exception e){
			return ResponseDto.successResp(false);
		}
	}

	/**
	 * 更新记账失败情况下的退款流水信息
	 * @param refOrdLog
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/updateErrRefOrders.do")
	ResponseDto updateErrRefOrders(@RequestBody RefOrdLog refOrdLog){
		return ResponseDto.successResp(ordLogManager.updateErrRefOrders(refOrdLog));
	}

	/**
	 * 根据退款交易状态查询退款订单流水列表
	 * @param txnStatus
	 * @param acctStatus
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/queryRefOrdersByStatus.do")
	ResponseDto<List<RefOrdLog>> queryRefOrdersByStatus(@RequestParam(value = "txnStatus") String txnStatus,
														@RequestParam(value = "acctStatus") String acctStatus){
		return ResponseDto.successResp(refOrdLogService.queryRefOrdersByStatus(txnStatus,acctStatus));

	}

	/**
	 * 根据退款记账状态查询退款订单流水列表
	 * @param acctStatus
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/queryRefOrdersByAcctStatus.do")
	ResponseDto<List<RefOrdLog>> queryRefOrdersByAcctStatus(@RequestParam(value = "acctStatus") String acctStatus){
		return ResponseDto.successResp(refOrdLogService.queryRefOrdersByAcctStatus(acctStatus));
	}

	/**
	 * 统计商户订单数据量
	 * @param bizSysId
	 * @param merchantId
	 * @param txnDate
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/countRefundOrder.do")
	public R countRefundOrder(@RequestParam(value="bizSysId") String bizSysId,
							  @RequestParam(value="merchantId") String merchantId, @RequestParam(value="txnDate") String txnDate){
		return R.ok(refOrdLogService.countRefundOrder(bizSysId, merchantId, txnDate));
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
	@RequestMapping("/pageQueryRefundOrder.do")
	public R pageQueryRefundOrder(@RequestParam("pageSize") int pageSize, @RequestParam("startIndex") int startIndex,
							   @RequestParam(value="bizSysId") String bizSysId, @RequestParam(value="merchantId") String merchantId,
							   @RequestParam(value="txnDate") String txnDate){
		return R.ok(refOrdLogService.pageQueryRefundOrder(pageSize, startIndex, bizSysId, merchantId, txnDate));
	}

}
