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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.service.order.dto.req.AdjustUpdateReqDto;
import com.sunyard.woopay.service.order.dto.req.QueryOrderLogAdjustReqDto;
import com.sunyard.woopay.service.order.dto.resp.QueryOrderLogAdjustRespDto;

import java.util.List;

/**
 * 订单调整记录表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:44
 */
public interface OrderLogAdjustService extends IService<OrderLogAdjust> {
	boolean saveInfo(OrderLogAdjust orderLogAdjust);

	OrderLogAdjust getByOrderId(String orderId,String adjustSource,String adjustMktId);

	//通过支付订单号查询已调整状态的调整订单
	List<OrderLogAdjust> queryByOrderId(String orderId);

	QueryOrderLogAdjustRespDto queryOrderLogAdjustPage(Page page , QueryOrderLogAdjustReqDto queryOrderLogAdjustReqDto);

	//通过调整流水号查询已调整状态的调整订单
	List<OrderLogAdjust> getByAdjustMktId(String adjustMktId);

	//通过订单号将调整订单状态置为已回退
	boolean returnByOrderId(String orderId,String adjustAcctStatus);

	List<OrderLogAdjust> getByOrderIdAndStatus(String orderId,String adjustAcctStatus);

	//通过订单号将调整订单状态
	boolean adjustUpdate(OrderLogAdjust orderLogAdjust);

	//通过支付订单号查询已调整状态的调整订单
	List<OrderLogAdjust> queryAdjust(OrderLogAdjust orderLogAdjust);

	//通过调整流水号查询已调整状态的调整订单
	List<OrderLogAdjust> getByAdjustMktIdList(String adjustMktId);

	//查询已登记或已调整订单
	List<OrderLogAdjust> AdjustMktIdList(String orderId);

}
