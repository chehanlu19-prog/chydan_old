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

package com.sunyard.woopay.service.order.service;

import cn.hutool.http.HttpResponse;
import cn.hutool.http.server.HttpServerResponse;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.data.entity.OrderContractInfo;
import com.sunyard.woopay.service.order.dto.OrderContractDto;
import org.apache.http.impl.bootstrap.HttpServer;

import javax.servlet.http.HttpServletResponse;

import javax.servlet.http.HttpServletResponse;

/**
 * 合同订单表
 *
 * @author pigx code generator
 * @date 2022-03-29 10:29:16
 */
public interface OrderContractInfoService extends IService<OrderContractInfo> {

	void updateStatus(String contractId, String type);

	/**
	 * 下载单个
	 * @param id
	 */
	void downloadByContract(Long id, HttpServletResponse response);

	/**
	 * 批量下载
	 * @param ids
	 */
	void downloadByContracts(String ids,HttpServletResponse response);

	Page<OrderContractInfo> pageList(Page page, OrderContractDto orderContractDto);
	void updateStatus(Long contractId, String type);

	boolean updateContractId(Long id, String contractId, String type);

	OrderContractInfo queryContractInfoByContractId(String contractId, String contractType);

	int updateDownloadStatus(OrderContractInfo orderContractInfo);

	Page<OrderContractInfo> pageInfo(Page page, String custormerId);

}
