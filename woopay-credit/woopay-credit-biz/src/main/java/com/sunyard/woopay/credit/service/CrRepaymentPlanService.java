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

package com.sunyard.woopay.credit.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.credit.dto.req.CrRepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.resp.CrRepaymentPlanResDto;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;

import java.util.List;

/**
 * 还款计划表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:21
 */
public interface CrRepaymentPlanService extends IService<CrRepaymentPlan> {

	/**
	 *借据还款计划查询
	 * @return
	 */
	List<CrRepaymentPlan> repaymentPlanQuery(CrRepaymentPlan crRepaymentPlan);

	/**
	 * 生成借据还款计划
	 * @param crRepaymentPlan
	 * @return
	 */
	int repaymentPlanCreate(CrRepaymentPlan crRepaymentPlan);

	/**
	 * 订单还款时更新还款计划
	 */
	int refundOrderUpdate(CrRepaymentPlan crRepaymentPlan,String iouId);

	/**
	 * 更新还款计划
	 */
	int updateRepaymentPlan(CrRepaymentPlan crRepaymentPlan,String payOrderId,String repayPlanId);

	/**
	 * 根据id查询还款计划
	 */
	CrRepaymentPlan queryRepayPlanById(String repayPlanId);

	/**
	 * 查询还款计划中为-还款中
	 */
	List<CrRepaymentPlan> getRepayStatus();

	List<CrRepaymentPlan> queryDayBeforeRepay();

    Page<CrRepaymentPlanResDto> queryPage(Page page, CrRepaymentPlanReqDto crRepaymentPlanReqDto);

}
