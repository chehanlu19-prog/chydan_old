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
import com.sunyard.woopay.credit.dto.req.RepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.req.UpdatePaymentPlanReqDto;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.mapper.CrRepaymentPlanMapper;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 还款计划表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:21
 */
@Service
public class CrRepaymentPlanServiceImpl extends ServiceImpl<CrRepaymentPlanMapper, CrRepaymentPlan> implements CrRepaymentPlanService {

	@Autowired
	private CrRepaymentPlanMapper crRepaymentPlanMapper;
	/**
	 * 借据还款计划查询
	 * @param reqDto
	 * @return
	 */
	@Override
	public CrRepaymentPlan repaymentPlanQuery(RepaymentPlanReqDto reqDto){
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("CUSTOMER_ID",reqDto.getCustomerId());
		queryWrapper.eq("PAY_ORDER_ID",reqDto.getOrderId());
		queryWrapper.eq("REPAY_STATUS",reqDto.getRepayStatus());
		queryWrapper.eq("BORROW_DATE",reqDto.getBorrowDate());
		return baseMapper.selectOne(queryWrapper);
	}

	/**
	 * 生成借据还款计划
	 * @param crRepaymentPlan
	 * @return
	 */
	@Override
	public int repaymentPlanCreate(CrRepaymentPlan crRepaymentPlan) {
		return baseMapper.insert(crRepaymentPlan);
	}

	/**
	 * 当订单发起退款时，更新还款计划
	 * @param crRepaymentPlan
	 * @return
	 */
	@Override
	public int refundOrderUpdate(CrRepaymentPlan crRepaymentPlan,String iouId) {
		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.eq("IOU_ID",iouId);
		return baseMapper.update(crRepaymentPlan,updateWrapper);
	}

	@Override
	public int updateRepaymentPlan(CrRepaymentPlan crRepaymentPlan,String iouId,String repayPlanId) {

		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.eq("IOU_ID",iouId);
		updateWrapper.eq("REPAY_PLAN_ID",repayPlanId);
		return baseMapper.update(crRepaymentPlan,updateWrapper);

	}

	@Override
	public CrRepaymentPlan queryRepayPlanById(String repayPlanId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("REPAY_PLAN_ID",repayPlanId);
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public List<CrRepaymentPlan> getRepayStatus() {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("REPAY_STATUS","2");
		return baseMapper.selectList(queryWrapper);
	}
}
