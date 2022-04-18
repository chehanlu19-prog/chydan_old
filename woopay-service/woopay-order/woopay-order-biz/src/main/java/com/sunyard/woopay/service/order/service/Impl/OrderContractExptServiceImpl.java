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

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.data.entity.OrderContractExpt;
import com.sunyard.woopay.data.mapper.OrderContractExptMapper;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractExptEnums;
import com.sunyard.woopay.service.order.service.OrderContractExptService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 异常处理表
 *
 * @author pigx code generator
 * @date 2022-03-29 10:29:16
 */
@Service
public class OrderContractExptServiceImpl extends ServiceImpl<OrderContractExptMapper, OrderContractExpt> implements OrderContractExptService {

	@Override
	public void updateStatus(OrderContractExpt expt) {
		LambdaUpdateWrapper<OrderContractExpt> wrapper = Wrappers.lambdaUpdate();
		if (StringUtils.isNotBlank(expt.getExptStatus())) {
			wrapper.set(OrderContractExpt::getExptStatus, expt.getExptStatus());
		}
		if (expt.getRetryNum() != null) {
			wrapper.set(OrderContractExpt::getRetryNum, expt.getRetryNum());
		}
		wrapper.eq(OrderContractExpt::getId, expt.getId());
		this.update(wrapper);
	}

	@Override
	public List<OrderContractExpt> findWaitDeal() {
		LambdaUpdateWrapper<OrderContractExpt> wrapper = Wrappers.lambdaUpdate();
		wrapper.eq(OrderContractExpt::getExptStatus, ContractExptEnums.EXPT_DEAL.getCode());
		wrapper.gt(OrderContractExpt::getRetryNum, 0);
		return this.list(wrapper);

	}
}
