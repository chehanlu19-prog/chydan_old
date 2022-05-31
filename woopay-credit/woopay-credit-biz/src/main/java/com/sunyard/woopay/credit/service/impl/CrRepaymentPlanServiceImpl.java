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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.DepositLoanStatusEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.dto.CollectionPo;
import com.sunyard.woopay.credit.dto.OverdueDetailQuery;
import com.sunyard.woopay.credit.dto.req.CrRepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.req.OverdueDetailQueryReqDto;
import com.sunyard.woopay.credit.dto.resp.CrRepaymentPlanResDto;
import com.sunyard.woopay.credit.dto.resp.OverdueDetailQueryRespDto;
import com.sunyard.woopay.credit.dto.resp.OverdueDetailRespDto;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.mapper.CrRepaymentPlanMapper;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 还款计划表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:21
 */
@Service
public class CrRepaymentPlanServiceImpl extends ServiceImpl<CrRepaymentPlanMapper, CrRepaymentPlan> implements CrRepaymentPlanService {

	/**
	 * 借据还款计划查询
	 *
	 * @return
	 */
	@Override
	public List<CrRepaymentPlan> repaymentPlanQuery(CrRepaymentPlan crRepaymentPlan) {
		QueryWrapper queryWrapper = new QueryWrapper();
		if (StringUtils.isNotEmpty(crRepaymentPlan.getPayOrderId())) {
			queryWrapper.eq("PAY_ORDER_ID", crRepaymentPlan.getPayOrderId());
		}
		if (StringUtils.isNotEmpty(crRepaymentPlan.getRepayStatus())) {
			queryWrapper.eq("REPAY_STATUS", crRepaymentPlan.getRepayStatus());
		}
		if (StringUtils.isNotEmpty(crRepaymentPlan.getRepayPlanId())) {
			queryWrapper.eq("REPAY_PLAN_ID", crRepaymentPlan.getRepayPlanId());
		}
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public List<CrRepaymentPlan> getRepayStatus() {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("REPAY_STATUS", "2");
		return baseMapper.selectList(queryWrapper);
	}

	/**
	 * 查询还款前一日
	 *
	 * @return
	 */
	@Override
	public List<CrRepaymentPlan> queryDayBeforeRepay() {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("REPAY_REMIND_START_TIME", LocalDateTime.now());
		return baseMapper.selectList(queryWrapper);
	}

	@Override
	public Page<CrRepaymentPlanResDto> queryPage(Page page, CrRepaymentPlanReqDto crRepaymentPlanReqDto) {
		if (crRepaymentPlanReqDto.getPlanRepayDate() != null && crRepaymentPlanReqDto.getPlanRepayDate().length > 0) {
			crRepaymentPlanReqDto.setStartPlanRepayDate(crRepaymentPlanReqDto.getPlanRepayDate()[0]);
			crRepaymentPlanReqDto.setEndPlanRepayDate(crRepaymentPlanReqDto.getPlanRepayDate()[1]);
		}
		return baseMapper.queryPage(page, crRepaymentPlanReqDto);
	}

	@Override
	public Integer todayOnOvdOrder(String merchantId) {
		return baseMapper.todayOnOvdOrder(merchantId);
	}

	@Override
	public String todayOvdOrder(String funderId, String nowDate, String merchantId) {
		return baseMapper.todayOvdOrder(funderId, nowDate, merchantId);
	}

	@Override
	public String todayOvdCust(String funderId, String nowDate, String merchantId) {
		return baseMapper.todayOvdCust(funderId, nowDate, merchantId);
	}

	@Override
	public String todayOvdAmt(String funderId, String nowDate, String merchantId) {
		return baseMapper.todayOvdAmt(funderId, nowDate, merchantId);
	}

	@Override
	public String todayBuyBackAmt(String funderId, String nowDate, String merchantId) {
		return baseMapper.todayBuyBackAmt(funderId, nowDate, merchantId);
	}

	@Override
	public String cusumBuybackAmt(String funderId, String merchantId) {
		return baseMapper.cusumBuybackAmt(funderId, merchantId);
	}

	@Override
	public List<CrRepaymentPlan> clear(String customerId,String nowDate,String merchantId) {
		return baseMapper.clear(customerId,nowDate,merchantId);
	}

	@Override
	public List<CrRepaymentPlan> prePayCust(String customerId,String nowDate,String merchantId) {
		return baseMapper.prePayCust(customerId,nowDate,merchantId);
	}

	@Override
	public CollectionPo cusumOvdOrder(String merchantId) {
		return baseMapper.cusumOvdOrder(merchantId);
	}

	@Override
	public List<CollectionPo> ovd6days(String merchantId) {
		return baseMapper.ovd6days(merchantId);
	}

	@Override
	public String onLoanAmt(String funderId, String merchantId) {
		return baseMapper.onLoanAmt(funderId, merchantId);
	}

	@Override
	public OverdueDetailRespDto overdueDetail(Page page, OverdueDetailQueryReqDto overdueDetailQueryReqDto) {
		OverdueDetailRespDto overdueDetailRespDto = new OverdueDetailRespDto();
		OverdueDetailQuery overdueDetailQuery = new OverdueDetailQuery();
		BeanUtils.copyProperties(overdueDetailQueryReqDto,overdueDetailQuery);
		if(overdueDetailQueryReqDto.getPlanRepayDate() !=null){
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
			String date = simpleDateFormat.format(overdueDetailQueryReqDto.getPlanRepayDate());
			overdueDetailQuery.setPlanRepayDate(date);
		}
		Page<OverdueDetailQueryRespDto> listPage = baseMapper.overdueDetail(page,overdueDetailQuery);
		List<OverdueDetailQueryRespDto> list = listPage.getRecords();
		overdueDetailRespDto.setList(list);
		overdueDetailRespDto.setTotal(listPage.getTotal());
		overdueDetailRespDto.setCurrent(listPage.getCurrent());
		overdueDetailRespDto.setSize(listPage.getSize());
		return overdueDetailRespDto;
	}

	@Override
	@Transactional(rollbackFor = {Exception.class})
	public R updDepositStatusById(List<String> id) {
		int i = -1 ;
		UpdateWrapper<CrRepaymentPlan> updateWrapper = new UpdateWrapper<>();

			updateWrapper.set("deposit_loan_status", DepositLoanStatusEnum.LOAN_DENY.getCode())
					.set("UPDATED_TIME", LocalDateTime.now())
					.in("REPAY_PLAN_ID", id);
			i = baseMapper.update(null, updateWrapper);



		if (i > 0){
			return  R.ok();
		}
		return R.failed();
	}

}
