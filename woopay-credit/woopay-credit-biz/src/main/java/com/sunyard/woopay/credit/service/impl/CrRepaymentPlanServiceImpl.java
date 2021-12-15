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

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.dto.resp.CrRepaymentPlanResDto;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.mapper.CrRepaymentPlanMapper;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
	private  CrIouInfoService crIouInfoService;

	/**
	 * 借据还款计划查询
	 * @return
	 */
	@Override
	public List<CrRepaymentPlan> repaymentPlanQuery(CrRepaymentPlan crRepaymentPlan){
		QueryWrapper queryWrapper = new QueryWrapper();
		if(StringUtils.isNotEmpty(crRepaymentPlan.getPayOrderId())){
			queryWrapper.eq("PAY_ORDER_ID",crRepaymentPlan.getPayOrderId());
		}
		if(StringUtils.isNotEmpty(crRepaymentPlan.getRepayStatus())){
			queryWrapper.eq("REPAY_STATUS",crRepaymentPlan.getRepayStatus());
		}
		if(StringUtils.isNotEmpty(crRepaymentPlan.getRepayPlanId())){
			queryWrapper.eq("REPAY_PLAN_ID",crRepaymentPlan.getRepayPlanId());
		}
		return baseMapper.selectList(queryWrapper);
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
	public int updateRepaymentPlan(CrRepaymentPlan crRepaymentPlan,String payOrderId,String repayPlanId) {
		UpdateWrapper updateWrapper = new UpdateWrapper();
		if(StringUtils.isNotEmpty(payOrderId)){
			updateWrapper.eq("PAY_ORDER_ID",payOrderId);
		}
		if(StringUtils.isNotEmpty(repayPlanId)){
			updateWrapper.eq("REPAY_PLAN_ID",repayPlanId);
		}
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

	/**
	 * 查询还款前一日
	 * @return
	 */
	@Override
	public List<CrRepaymentPlan> queryDayBeforeRepay() {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("REPAY_REMIND_START_TIME", LocalDateTime.now());
		return baseMapper.selectList(queryWrapper);
	}

    @Override
    public Page<CrRepaymentPlanResDto> queryPage(Page page, CrRepaymentPlan crRepaymentPlan) {
		QueryWrapper<CrRepaymentPlan> query = Wrappers.query(crRepaymentPlan);
		Page page1 = this.page(page, query);
		List<CrRepaymentPlan> records = page1.getRecords();
		List<CrRepaymentPlanResDto> list = new ArrayList<>();
		for (int i = 0; i < records.size(); i++) {
			CrRepaymentPlanResDto crRepaymentPlanResDto = new CrRepaymentPlanResDto();
			BeanUtil.copyProperties(records.get(i), crRepaymentPlanResDto);
			String iouId = records.get(i).getIouId();
			CrIouInfo crIouInfo = crIouInfoService.getById(iouId);
			crRepaymentPlanResDto.setCustomerId(crIouInfo.getCustomerId());
			crRepaymentPlanResDto.setCustomerName(crIouInfo.getCustomerName());
			crRepaymentPlanResDto.setMerchantId(crIouInfo.getMerchantId());
			crRepaymentPlanResDto.setMerchantName(crIouInfo.getMerchantName());
			crRepaymentPlanResDto.setFunderId(crIouInfo.getFunderId());
			crRepaymentPlanResDto.setFunderName(crIouInfo.getFunderName());
			list.add(crRepaymentPlanResDto);
		}
		Page<CrRepaymentPlanResDto> crRepaymentPlanResDtoPage = new Page<>();
		BeanUtil.copyProperties(page1,crRepaymentPlanResDtoPage);
		crRepaymentPlanResDtoPage.setRecords(list);
		return crRepaymentPlanResDtoPage;
    }
}
