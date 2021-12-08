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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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
		orderLogSplit.setSplitStatus("1");//1-已登记、2-分账中、3-已分账、4-分账失败 5-已记账
		orderLogSplit.setDeletedFlag("N");//未删除标记
		orderLogSplit.setUpdatedTime(currentTime);
		orderLogSplit.setCreatedTime(currentTime);
		return super.save(orderLogSplit);
	}

	@Override
	public boolean updateBatchSplitInfo(List<OrderLogSplit> spList, String status) {

		//更新分账结果- 1-已分账
		List<OrderLogSplit> finallySplit = new ArrayList<>();
		for (OrderLogSplit orderLogSplit : spList){
			orderLogSplit.setSplitStatus(status);
			orderLogSplit.setUpdatedTime(LocalDateTime.now());
			finallySplit.add(orderLogSplit);
		}
		return super.updateBatchById(finallySplit);
	}

}
