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
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.data.entity.OrderContractInfo;
import com.sunyard.woopay.data.mapper.OrderContractInfoMapper;
import com.sunyard.woopay.service.order.dto.req.QueryTsContractReqDto;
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
	public void updateStatus(Long contractInfoId, String type) {

		String signDate = DateUtils.getDateTime();
		OrderContractInfo info = this.getById(contractInfoId);
		if (info != null) {
			if (ContractTypeEnums.TS.getCode().equals(type)) {
				info.setTsContractName(TS + "-" + info.getTsContractId() + signDate);
				info.setTsContractStatus(ContractStatusEnums.CT_DONE.getCode());
				info.setTsValidDate(strToDate(signDate));
			} else {
				info.setApContractId(AP + "-" + info.getApContractId() + signDate);
				info.setApContractStatus(ContractStatusEnums.CT_DONE.getCode());
				info.setApValidDate(strToDate(signDate));
			}

			info.setUpdatedTime(LocalDateTime.now());
			this.updateById(info);
		}
	}

	@Override
	public boolean updateContractId(Long id, String contractId, String type) {
		OrderContractInfo info = this.getById(id);
		if (info != null) {
			if (ContractTypeEnums.TS.getCode().equals(type)) {
				info.setTsContractId(contractId);
			} else {
				info.setApContractId(contractId);
			}
			return this.updateById(info);
		}
		return false;
	}

	/**
	 * 根据合同id查询合同名称
	 *
	 * @param contractId   合同id
	 * @param contractType 合同类型
	 * @return
	 */
	@Override
	public OrderContractInfo queryContractInfoByContractId(String contractId, String contractType) {
		QueryWrapper<OrderContractInfo> wrapper = new QueryWrapper<>();
		if (ContractTypeEnums.TS.getCode().equalsIgnoreCase(contractType)) {
			wrapper.eq("ts_contract_id", contractId);
		}else if (ContractTypeEnums.AP.getCode().equalsIgnoreCase(contractType)){
			wrapper.eq("ap_contract_id",contractId);
		}
		OrderContractInfo contractInfo = this.getOne(wrapper);
		return contractInfo;
	}

	@Override
	public int updateDownloadStatus(OrderContractInfo orderContractInfo) {

		int i = baseMapper.updateById(orderContractInfo);
		return i;
	}

	/**
	 * 用户合同列表分页查询
	 * @param page
	 * @param custormerId 用户号
	 * @return
	 */
	@Override
	public Page<OrderContractInfo> pageInfo(Page page,String custormerId) {



		// eq相等   ne、neq不相等，   gt大于， lt小于 gte、ge大于等于   lte、le 小于等于
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("customer_id",custormerId);
		queryWrapper.orderByDesc("created_time");
		return baseMapper.selectPage(page,queryWrapper);
	}


	private LocalDateTime strToDate(String date) {
		return LocalDateTime.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
	}
}
