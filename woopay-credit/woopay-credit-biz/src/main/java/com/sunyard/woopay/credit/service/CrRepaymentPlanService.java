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
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.dto.CollectionPo;
import com.sunyard.woopay.credit.dto.req.CrRepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.req.OverdueDetailQueryReqDto;
import com.sunyard.woopay.credit.dto.resp.CrRepaymentPlanResDto;
import com.sunyard.woopay.credit.dto.resp.OverdueDetailRespDto;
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
	 * 查询还款计划中为-还款中
	 */
	List<CrRepaymentPlan> getRepayStatus();

	List<CrRepaymentPlan> queryDayBeforeRepay();

    Page<CrRepaymentPlanResDto> queryPage(Page page, CrRepaymentPlanReqDto crRepaymentPlanReqDto);

	//查询在逾期状态订单数
	Integer todayOnOvdOrder(String merchantId);

    //查询逾期订单
	String todayOvdOrder(String funderId,String merchantId,String nowDate);

	//查询逾期用户
	String todayOvdCust(String funderId,String merchantId,String nowDate);

	//查询逾期金额
	String todayOvdAmt(String funderId,String merchantId,String nowDate);
	//当日需回购金额
	String todayBuyBackAmt(String funderId,String merchantId,String nowDate);

	//累计逾期回购金额
	String cusumBuybackAmt(String funderId,String merchantId);

	CollectionPo cusumOvdOrder(String merchantId);

	List<CollectionPo> ovd6days(String merchantId);

	String onLoanAmt(String funderId,String merchantId);

	OverdueDetailRespDto overdueDetail(Page page, OverdueDetailQueryReqDto overdueDetailQueryReqDto);

	List<CrRepaymentPlan> clear(String customerId,String nowDate,String merchantId);

	List<CrRepaymentPlan> prePayCust(String customerId,String nowDate,String merchantId);

	//根据还款计划id更新保证金放款状态
	R updDepositStatusById(List<String> id);
}
