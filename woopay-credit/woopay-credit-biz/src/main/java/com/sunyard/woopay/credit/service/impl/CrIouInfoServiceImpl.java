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
package com.sunyard.woopay.credit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.mapper.CrIouInfoMapper;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 借据信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:25
 */
@Service
public class CrIouInfoServiceImpl extends ServiceImpl<CrIouInfoMapper, CrIouInfo> implements CrIouInfoService {

	@Autowired
	private CrIouInfoMapper crIouInfoMapper;

	@Override
	public String iouInfoCreate(CrIouInfo crIouInfo) {
		baseMapper.insert(crIouInfo);
		return crIouInfo.getIouId();
	}

	@Override
	public int makeLoanUpdate(CrIouInfo crIouInfo,String payOrderId) {
		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.eq("PAY_ORDER_NO",payOrderId);
		return baseMapper.update(crIouInfo,updateWrapper);
	}

	@Override
	public int updateIouInfo(CrIouInfo crIouInfo,String iouId) {
		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.eq("IOU_ID",iouId);
		return baseMapper.update(crIouInfo,updateWrapper);
	}

	//根据借据号查询借据信息
	@Override
	public CrIouInfo queryIouInfoByIouId(String iouId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("iou_id",iouId);
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public CrIouInfo getIouInfoByOrderId(String orderId,String borrowDate,String customerId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("PAY_ORDER_NO",orderId);
		queryWrapper.eq("BORROW_DATE",borrowDate);
		queryWrapper.eq("CUSTOMER_ID",customerId);
		return baseMapper.selectOne(queryWrapper);
	}
}
