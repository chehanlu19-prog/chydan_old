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
package com.sunyard.woopay.service.order.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.AdjustAcctStatusEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.mapper.OrderLogAdjustMapper;
import com.sunyard.woopay.service.order.dto.req.AdjustUpdateReqDto;
import com.sunyard.woopay.service.order.dto.req.QueryOrderLogAdjustReqDto;
import com.sunyard.woopay.service.order.dto.resp.QueryOrderLogAdjustRespDto;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单调整记录表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:44
 */
@Service
public class OrderLogAdjustServiceImpl extends ServiceImpl<OrderLogAdjustMapper, OrderLogAdjust> implements OrderLogAdjustService {

	@Override
	public boolean saveInfo(OrderLogAdjust orderLogAdjust) {
		java.time.LocalDateTime currentTime = LocalDateTime.now();
		orderLogAdjust.setAdjustMktStatus("0");
		orderLogAdjust.setAdjustAcctStatus("0");
		orderLogAdjust.setAdjustAcctStatus(AdjustAcctStatusEnum.REGISTERED.getCode());
		orderLogAdjust.setCurrency("CNY");
		orderLogAdjust.setDeletedFlag("0");//未删除标记
		orderLogAdjust.setUpdatedTime(currentTime);
		orderLogAdjust.setCreatedTime(currentTime);
		return super.save(orderLogAdjust);
	}

	@Override
	public List<OrderLogAdjust> queryByOrderId(String orderId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("ORDER_ID",orderId);
		queryWrapper.eq("adjust_acct_status", AdjustAcctStatusEnum.ADJUSTED.getCode());
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public OrderLogAdjust getByOrderId(String orderId, String adjustSource, String adjustMktId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("order_id",orderId);
		queryWrapper.eq("adjust_source",adjustSource);
		queryWrapper.eq("adjust_mkt_id",adjustMktId);
		return baseMapper.selectOne(queryWrapper);
	}


	/**
	 * 前端查询订单调整信息表
	 * @return
	 */
	@Override
	public QueryOrderLogAdjustRespDto queryOrderLogAdjustPage(Page page , QueryOrderLogAdjustReqDto queryOrderLogAdjustReqDto) {
		QueryWrapper queryWrapper = new QueryWrapper();
		if(StringUtils.isNotEmpty(queryOrderLogAdjustReqDto.getOrderId())){
			queryWrapper.like("order_id",queryOrderLogAdjustReqDto.getOrderId());
		}
		queryWrapper.orderByDesc("adjust_id");
		IPage<OrderLogAdjust> orderInfo = super.page(page, queryWrapper);
		List<OrderLogAdjust> list = orderInfo.getRecords();
		QueryOrderLogAdjustRespDto queryOrderLogAdjustRespDto = new QueryOrderLogAdjustRespDto();
		queryOrderLogAdjustRespDto.setList(list);
		queryOrderLogAdjustRespDto.setNum(orderInfo.getTotal());
		return queryOrderLogAdjustRespDto;
	}

	@Override
	public List<OrderLogAdjust> getByAdjustMktId(String adjustMktId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("adjust_mkt_id",adjustMktId);
		queryWrapper.eq("adjust_acct_status", AdjustAcctStatusEnum.ADJUSTED.getCode());
		return baseMapper.selectList(queryWrapper);
	}


	@Override
	public boolean returnByOrderId(String orderId,String adjustAcctStatus) {
		//List<OrderLogAdjust> list = queryByOrderId(orderId);
		String status = null;
		if(AdjustAcctStatusEnum.ADJUSTED.getCode().equals(adjustAcctStatus)){
			status = AdjustAcctStatusEnum.REGISTERED.getCode();
		}else if (AdjustAcctStatusEnum.BACK.getCode().equals(adjustAcctStatus)){
			status = AdjustAcctStatusEnum.ADJUSTED.getCode();
		}
		List<OrderLogAdjust> list = getByOrderIdAndStatus(orderId,status);
		List<OrderLogAdjust> finallyList = new ArrayList<>();
		for(OrderLogAdjust orderLogAdjust : list){
			OrderLogAdjust ord = new OrderLogAdjust();
			ord.setAdjustId(orderLogAdjust.getAdjustId());
			ord.setAdjustAcctStatus(adjustAcctStatus);
			ord.setUpdatedTime(LocalDateTime.now());
			finallyList.add(ord);
		}
		return super.updateBatchById(finallyList);
	}

	@Override
	public List<OrderLogAdjust> getByOrderIdAndStatus(String orderId, String adjustAcctStatus) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("ORDER_ID",orderId);
		queryWrapper.eq("adjust_acct_status", adjustAcctStatus);
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public boolean adjustUpdate(OrderLogAdjust orderLogAdjust) {
		List<OrderLogAdjust> list = AdjustMktIdList(orderLogAdjust.getOrderId());
		List<OrderLogAdjust> finallyList = new ArrayList<>();
		for(OrderLogAdjust logAdjust : list){
			OrderLogAdjust ord = new OrderLogAdjust();
			ord.setAdjustId(logAdjust.getAdjustId());
			ord.setAdjustAcctStatus(orderLogAdjust.getAdjustAcctStatus());
			ord.setUpdatedTime(LocalDateTime.now());
			finallyList.add(ord);
		}
		return super.updateBatchById(finallyList);
	}

	@Override
	public List<OrderLogAdjust> queryAdjust(OrderLogAdjust orderLogAdjust) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("ORDER_ID",orderLogAdjust.getOrderId());
		queryWrapper.eq("adjust_acct_status", orderLogAdjust.getAdjustAcctStatus());
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public List<OrderLogAdjust> getByAdjustMktIdList(String adjustMktId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("adjust_mkt_id",adjustMktId);
		queryWrapper.notIn("adjust_acct_status", AdjustAcctStatusEnum.BACK.getCode(),AdjustAcctStatusEnum.CLOSED.getCode());
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public List<OrderLogAdjust> AdjustMktIdList(String orderId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("order_id",orderId);
		queryWrapper.in("adjust_acct_status", AdjustAcctStatusEnum.REGISTERED.getCode(),AdjustAcctStatusEnum.ADJUSTED.getCode());
		return baseMapper.selectList(queryWrapper);
	}

}
