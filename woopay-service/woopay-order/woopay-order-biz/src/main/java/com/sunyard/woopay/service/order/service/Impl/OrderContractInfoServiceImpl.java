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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.data.entity.OrderContractInfo;
import com.sunyard.woopay.data.mapper.OrderContractInfoMapper;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractStatusEnums;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractTypeEnums;
import com.sunyard.woopay.service.order.service.OrderContractInfoService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 合同订单表
 *
 * @author pigx code generator
 * @date 2022-03-29 10:29:16
 */
@Service
public class OrderContractInfoServiceImpl extends ServiceImpl<OrderContractInfoMapper, OrderContractInfo> implements OrderContractInfoService {


	private static final String TS = "分期付款合同书";
	private static final String AP = "应收账款债券转让申请书及保理商核准单";

	@Override
	public void updateStatus(String contractId, String type) {

		String signDate = DateUtils.getDateTime();
		LambdaQueryWrapper<OrderContractInfo> wrapper = Wrappers.lambdaQuery();
		if (ContractTypeEnums.TS.getCode().equals(type)) {
			wrapper.eq(OrderContractInfo::getTsContractId, contractId);
		} else {
			wrapper.eq(OrderContractInfo::getApContractId, contractId);
		}
		wrapper.last(" limit 1");
		OrderContractInfo info = this.getOne(wrapper);
		if (info != null) {
			if (ContractTypeEnums.TS.getCode().equals(type)) {
				info.setTsContractName(TS + "-" + contractId + signDate);
				info.setTsContractStatus(ContractStatusEnums.CT_DONE.getCode());
				info.setTsValidDate(strToDate(signDate));
			} else {
				info.setApContractId(AP + "-" + contractId + signDate);
				info.setApContractStatus(ContractStatusEnums.CT_DONE.getCode());
				info.setApValidDate(strToDate(signDate));
			}
		}
	}

	private LocalDateTime strToDate(String date) {
		return LocalDateTime.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
	}
}
