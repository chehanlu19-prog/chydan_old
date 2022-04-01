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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.exchange.dto.ApiReqContractDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.log.annotation.SysLog;

import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.OrderContractInfo;
import com.sunyard.woopay.service.core.dto.req.StatCodeDownloadReqDto;
import com.sunyard.woopay.service.order.bestSign.BestSignManager;
import com.sunyard.woopay.service.order.dto.OrderContractDto;
import com.sunyard.woopay.common.excel.annotation.ResponseExcel;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.data.entity.OrderContractInfo;
import com.sunyard.woopay.service.order.dto.req.QueryTsContractReqDto;
import com.sunyard.woopay.service.order.dto.req.TsContractReqDto;
import com.sunyard.woopay.service.order.manager.ContractDownLoadManager;
import com.sunyard.woopay.service.order.manager.TsContractManager;
import com.sunyard.woopay.service.order.service.OrderContractInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 合同订单表
 *
 * @author pigx code order
 * @date 2022-03-29 10:29:16
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/ordercontractinfo")
@Api(value = "contract", tags = "合同订单表管理")
public class OrderContractInfoController {

	private final OrderContractInfoService orderContractInfoService;

	@Autowired
	private TsContractManager tsContractManager;

	@Autowired
	private ContractDownLoadManager contractDownLoadManager;

	/**
	 * 分页查询
	 *
	 * @param page              分页对象
	 * @param orderContractInfo 合同订单表
	 * @return
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@GetMapping("/page")
	@PreAuthorize("@pms.hasPermission('order_ordercontractinfo_view')")
	public R getOrderContractInfoPage(Page page, OrderContractInfo orderContractInfo) {
		return R.ok(orderContractInfoService.page(page, Wrappers.query(orderContractInfo)));
	}


	/**
	 * 通过id查询合同订单表
	 *
	 * @param id id
	 * @return R
	 */
	@ApiOperation(value = "通过id查询", notes = "通过id查询")
	@GetMapping("/{id}")
	@PreAuthorize("@pms.hasPermission('order_ordercontractinfo_view')")
	public R getById(@PathVariable("id") Long id) {
		return R.ok(orderContractInfoService.getById(id));
	}

	/**
	 * 新增合同订单表
	 *
	 * @param orderContractInfo 合同订单表
	 * @return R
	 */
	@ApiOperation(value = "新增合同订单表", notes = "新增合同订单表")
	@SysLog("新增合同订单表")
	@PostMapping
	@PreAuthorize("@pms.hasPermission('order_ordercontractinfo_add')")
	public R save(@RequestBody OrderContractInfo orderContractInfo) {
		return R.ok(orderContractInfoService.save(orderContractInfo));
	}

	/**
	 * 修改合同订单表
	 *
	 * @param orderContractInfo 合同订单表
	 * @return R
	 */
	@ApiOperation(value = "修改合同订单表", notes = "修改合同订单表")
	@SysLog("修改合同订单表")
	@PutMapping
	@PreAuthorize("@pms.hasPermission('order_ordercontractinfo_edit')")
	public R updateById(@RequestBody OrderContractInfo orderContractInfo) {
		return R.ok(orderContractInfoService.updateById(orderContractInfo));
	}

	/**
	 * 通过id删除合同订单表
	 *
	 * @param id id
	 * @return R
	 */
	@ApiOperation(value = "通过id删除合同订单表", notes = "通过id删除合同订单表")
	@SysLog("通过id删除合同订单表")
	@DeleteMapping("/{id}")
	@PreAuthorize("@pms.hasPermission('order_ordercontractinfo_del')")
	public R removeById(@PathVariable Long id) {
		return R.ok(orderContractInfoService.removeById(id));
	}


	/**
	 * 导出excel 表格
	 *
	 * @param orderContractInfo 查询条件
	 * @return excel 文件流
	 */
	@ResponseExcel
	@GetMapping("/export")
	@PreAuthorize("@pms.hasPermission('order_ordercontractinfo_export')")
	public List<OrderContractInfo> export(OrderContractInfo orderContractInfo) {
		return orderContractInfoService.list(Wrappers.query(orderContractInfo));
	}

	/**
	 * 分页查询-资方-查协议
	 *
	 * @param page             分页对象
	 * @param orderContractDto 合同订单表
	 * @return
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@GetMapping("/queryByFunder")
	@PreAuthorize("@pms.hasPermission('order_ordercontractinfo_view')")
	public R queryByFunder(Page page, OrderContractDto orderContractDto) {
		return R.ok(R.ok(orderContractInfoService.pageList(page, orderContractDto)));
	}

	/**
	 * 分页查询-商户-查协议
	 *
	 * @param page             分页对象
	 * @param orderContractDto 合同订单表
	 * @return
	 */
	@ApiOperation(value = "分页查询", notes = "分页查询")
	@GetMapping("/queryByMerchant")
	@PreAuthorize("@pms.hasPermission('order_ordercontractinfo_view')")
	public R queryByMerchant(Page page, OrderContractDto orderContractDto) {
		return R.ok(orderContractInfoService.pageList(page, orderContractDto));
	}

	/**
	 * 下载合同文件单个
	 *
	 * @param orderContractInfo
	 * @param httpResponse
	 */
	@ApiOperation(value = "下载合同文件", notes = "下载合同文件")
	@PostMapping("/DownloadByContract")
	public void downloadByContract(@RequestBody OrderContractInfo orderContractInfo, HttpServletResponse httpResponse) {
		orderContractInfoService.downloadByContract(orderContractInfo.getId(), httpResponse);
	}

	/**
	 * 下载合同文件-批量
	 *
	 * @param orderContractDto
	 * @param httpResponse
	 */
	@ApiOperation(value = "下载合同文件", notes = "下载合同文件")
	@PostMapping("/DownloadByContracts")
	public void downloadByContracts(@RequestBody OrderContractDto orderContractDto, HttpServletResponse httpResponse) {
		orderContractInfoService.downloadByContracts(orderContractDto.getIds(), httpResponse);
	}

	/**
	 * 根据用户id,查询用户的分期合同列表
	 *
	 * @param queryTsContractReqDto 用户id，分页参数
	 */
	@Inner(value = false)
	@ApiOperation(value = "根据用户id,查询用户的分期合同列表", notes = "根据用户id,查询用户的分期合同列表")
	@PostMapping("/queryPageByCustomer")
	public R queryPageByCustomer(@RequestBody QueryTsContractReqDto queryTsContractReqDto) {
		R r = tsContractManager.refundResultNotify(queryTsContractReqDto);
		return r;
	}

	@Inner(value = false)
	@PostMapping(value = "/contract/downloadByOrder")
	public R<String> downloadByOrder(@RequestBody ApiReqContractDto apiReqContractDto) {
		return contractDownLoadManager.downloadByOrder(apiReqContractDto);
	}

	@Inner(false)
	@PostMapping(value = "/contract/downloadByContract")
	R<String> downloadByContract(@RequestBody TsContractReqDto tsContractReqDto, @RequestHeader(SecurityConstants.FROM) String from) {

		return tsContractManager.tsContractDownload(tsContractReqDto);
	}

	@Inner(value = false)
	@PostMapping(value = "/contract/downloadByOrder")
	public R<String> downloadByOrder(@RequestBody ApiReqContractDto apiReqContractDto, @RequestHeader(SecurityConstants.FROM) String from) {
		return contractDownLoadManager.downloadByOrder(apiReqContractDto);
	}


}
