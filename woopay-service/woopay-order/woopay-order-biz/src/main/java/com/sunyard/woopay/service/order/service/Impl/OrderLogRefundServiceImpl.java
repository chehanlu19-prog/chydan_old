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
import com.sunyard.woopay.common.core.constant.enums.RefundStatusEnum;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.mapper.OrderLogRefundMapper;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:53
 */
@Service
public class OrderLogRefundServiceImpl extends ServiceImpl<OrderLogRefundMapper, OrderLogRefund> implements OrderLogRefundService {

	@Override
	public boolean saveInfo(OrderLogRefund orderLogRefund) {
		java.time.LocalDateTime currentTime = LocalDateTime.now();
		orderLogRefund.setRefundStatus(RefundStatusEnum.WAIT_REFUND.getCode());//1 未退款
		orderLogRefund.setChargeOffStatus("1");//1 未落账、2 落账中、3 已落账
		orderLogRefund.setReqTime(LocalDateTime.now());
		orderLogRefund.setGalleryFeeAmt(new BigDecimal(0.00));
		orderLogRefund.setDeletedFlag("N");//未删除标记
		orderLogRefund.setUpdatedTime(currentTime);
		orderLogRefund.setCreatedTime(currentTime);
		return super.save(orderLogRefund);
	}

	/**
	 * 创建订单退款流水表
	 * @return
	 */
	@Override
	public OrderLogRefund queryByOutOrderId(String outOrderId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("OUT_ORDER_ID",outOrderId);
		return baseMapper.selectOne(queryWrapper);
	}

	/**
	 * 更新退款订单状态
	 * @return
	 */
	@Override
	public boolean updateRefundStatus(String refundId,String refundStatus,String chargeOffStatus) {
		OrderLogRefund ordRefund = new OrderLogRefund();
		ordRefund.setRefundId(refundId);
		ordRefund.setRefundStatus(refundStatus);
		ordRefund.setChargeOffStatus(chargeOffStatus);
		ordRefund.setUpdatedTime(LocalDateTime.now());
		return super.updateById(ordRefund);
	}

}
