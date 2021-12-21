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
import com.sunyard.woopay.common.core.constant.enums.GalleryOrderStatusEnum;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.mapper.OrderLogGalleryMapper;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 订单支付通道流水表
 *
 * @author li.xiang
 * @date 2021-11-30 12:08:21
 */
@Service
public class OrderLogGalleryServiceImpl extends ServiceImpl<OrderLogGalleryMapper, OrderLogGallery> implements OrderLogGalleryService {

	@Override
	public boolean saveInfo(OrderLogGallery orderLogGallery) {
		java.time.LocalDateTime currentTime = LocalDateTime.now();
		orderLogGallery.setTrxStatus(GalleryOrderStatusEnum.WAIT_PAY.getCode());//1 待支付、2 支付中、3 已支付、4支付失败 5 已记账
		orderLogGallery.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());//未删除标记
		orderLogGallery.setUpdatedTime(currentTime);
		orderLogGallery.setCreatedTime(currentTime);
		return super.save(orderLogGallery);
	}

	@Override
	public boolean updateByOrderInfo(OrderLogGallery orderLogGallery) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("gallery_order_id",orderLogGallery.getGalleryOrderId());
		return super.update(orderLogGallery,queryWrapper);
	}

	/**
	 * 更新退款订单状态
	 * @return
	 */
	@Override
	public boolean updateGalleryStatus(OrderLogGallery orderLogGallery, String trxStatus) {
		OrderLogGallery galleryPay = new OrderLogGallery();
		galleryPay.setGalleryOrderId(orderLogGallery.getGalleryOrderId());
		galleryPay.setTrxStatus(trxStatus);
		galleryPay.setUpdatedTime(LocalDateTime.now());
		return super.updateById(galleryPay);
	}
}
