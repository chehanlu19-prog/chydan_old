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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.data.mapper.OrderLogSplitMapper;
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
			finallySplit.add(orderLogSplit);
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
}
