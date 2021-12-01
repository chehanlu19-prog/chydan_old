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
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.data.mapper.OrderLogRefundMapper;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import org.springframework.stereotype.Service;

/**
 * 退款订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:53
 */
@Service
public class OrderLogRefundServiceImpl extends ServiceImpl<OrderLogRefundMapper, OrderLogRefund> implements OrderLogRefundService {


	/**
	 * 创建订单退款流水表
	 * @param orderLogRefund
	 * @return
	 */
	@Override
	public int orderLogRefund(OrderLogRefund orderLogRefund) {
		return baseMapper.insert(orderLogRefund);
	}

	/**
	 * 更新退款订单状态
	 * @param orderLogRefund
	 * @return
	 */
	@Override
	public int updateOrderLogRefund(OrderLogRefund orderLogRefund) {
		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.eq("ORDER_STATUS",orderLogRefund.getOrderStatus());
		return baseMapper.update(orderLogRefund,updateWrapper);
	}

}
