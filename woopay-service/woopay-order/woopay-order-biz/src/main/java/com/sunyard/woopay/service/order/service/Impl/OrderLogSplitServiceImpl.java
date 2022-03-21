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
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.data.mapper.OrderLogSplitMapper;
import com.sunyard.woopay.service.order.dto.req.QueryOrderLogSplitReqDto;
import com.sunyard.woopay.service.order.dto.resp.QueryOrderLogSplitRespDto;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 分账流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:49
 */
@Service
public class OrderLogSplitServiceImpl extends ServiceImpl<OrderLogSplitMapper, OrderLogSplit> implements OrderLogSplitService {

	@Override
	public boolean saveInfo(OrderLogSplit orderLogSplit) {
		java.time.LocalDateTime currentTime = LocalDateTime.now();
		orderLogSplit.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());//未删除标记
		orderLogSplit.setUpdatedTime(currentTime);
		orderLogSplit.setCreatedTime(currentTime);
		return super.save(orderLogSplit);
	}

	@Override
	public boolean updateBatchSplitInfo(List<OrderLogSplit> spList, String status) {
		List<OrderLogSplit> finallySplit = new ArrayList<>();
		for (OrderLogSplit orderLogSplit : spList){
			OrderLogSplit ordSplit = new OrderLogSplit();
			ordSplit.setSplitId(orderLogSplit.getSplitId());
			ordSplit.setSplitStatus(status);
			ordSplit.setUpdatedTime(LocalDateTime.now());
			finallySplit.add(ordSplit);
		}
		return super.updateBatchById(finallySplit);
	}
	/**
	 * 更新分账状态
	 * @return
	 */
	@Override
	public boolean updateSplitStatus(OrderLogSplit orderLogSplit, String splitStatus) {
		OrderLogSplit ordSplit = new OrderLogSplit();
		ordSplit.setSplitId(orderLogSplit.getSplitId());
		ordSplit.setSplitStatus(splitStatus);
		if(StringUtils.isNotEmpty(orderLogSplit.getTrxPayTime())){
			ordSplit.setTrxPayTime(orderLogSplit.getTrxPayTime());
		}
		if(StringUtils.isNotEmpty(orderLogSplit.getRespCode())){
			ordSplit.setRespCode(orderLogSplit.getRespCode());
		}
		if(StringUtils.isNotEmpty(orderLogSplit.getRespMsg())){
			ordSplit.setRespMsg(orderLogSplit.getRespMsg());
		}
		ordSplit.setUpdatedTime(LocalDateTime.now());
		return super.updateById(ordSplit);
	}

	@Override
	public List<OrderLogSplit> queryOrderLogSplit(String orderId,String splitType) {
		QueryWrapper queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("ORDER_ID",orderId);
		queryWrapper.eq("SPLIT_TYPE",splitType);
		return baseMapper.selectList(queryWrapper);
	}


	/**
	 * 前端查询分账信息表
	 * @return
	 */
	@Override
	public QueryOrderLogSplitRespDto queryOrderLogSplitPage(Page page , QueryOrderLogSplitReqDto queryOrderLogSplitReqDto) {
		QueryWrapper queryWrapper = new QueryWrapper();
		if(StringUtils.isNotEmpty(queryOrderLogSplitReqDto.getSplitId())){
			queryWrapper.like("split_id",queryOrderLogSplitReqDto.getSplitId());
		}
		if(StringUtils.isNotEmpty(queryOrderLogSplitReqDto.getOrderId())){
			queryWrapper.like("order_id",queryOrderLogSplitReqDto.getOrderId());
		}
		if(StringUtils.isNotEmpty(queryOrderLogSplitReqDto.getAdjustId())){
			queryWrapper.like("adjust_id",queryOrderLogSplitReqDto.getAdjustId());
		}
		if(StringUtils.isNotEmpty(queryOrderLogSplitReqDto.getSplitType())){
			queryWrapper.eq("split_type",queryOrderLogSplitReqDto.getSplitType());
		}
		if(StringUtils.isNotEmpty(queryOrderLogSplitReqDto.getSplitStatus())){
			queryWrapper.eq("split_status",queryOrderLogSplitReqDto.getSplitStatus());
		}
		if(queryOrderLogSplitReqDto.getCreatedTime()!=null && queryOrderLogSplitReqDto.getCreatedTime().size()==2){
			if(StringUtils.isNotEmpty(queryOrderLogSplitReqDto.getCreatedTime().get(0)) && queryOrderLogSplitReqDto.getCreatedTime().get(0).length()>=10) {
				String afterDate = queryOrderLogSplitReqDto.getCreatedTime().get(0).substring(0,10);
				queryWrapper.ge("DATE_FORMAT(CREATED_TIME,'%Y-%m-%d')",afterDate);
			}
			if(StringUtils.isNotEmpty(queryOrderLogSplitReqDto.getCreatedTime().get(1)) && queryOrderLogSplitReqDto.getCreatedTime().get(1).length()>=10) {
				String beforeDate = queryOrderLogSplitReqDto.getCreatedTime().get(1).substring(0,10);
				queryWrapper.le("DATE_FORMAT(CREATED_TIME,'%Y-%m-%d')",beforeDate);
			}
		}


		queryWrapper.orderByDesc("split_id");
		IPage<OrderLogSplit> orderInfo = super.page(page, queryWrapper);
		List<OrderLogSplit> list = orderInfo.getRecords();
		QueryOrderLogSplitRespDto queryOrderLogSplitRespDto = new QueryOrderLogSplitRespDto();
		queryOrderLogSplitRespDto.setList(list);
		queryOrderLogSplitRespDto.setNum(orderInfo.getTotal());
		return queryOrderLogSplitRespDto;
	}
}
